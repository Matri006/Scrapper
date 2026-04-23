package backend.academy.linktracker.scrapper.outbox.services;

import backend.academy.dto.requests.LinkUpdate;
import backend.academy.kafka.LinkUpdateEvent;
import backend.academy.linktracker.scrapper.outbox.entity.OutboxEvent;
import backend.academy.linktracker.scrapper.outbox.enums.Status;
import backend.academy.linktracker.scrapper.outbox.repositories.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {
    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private final OutboxRepository repository;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publish() {
        List<OutboxEvent> events =
            repository.findForUpdate(Status.NEW.name(), 100);

        if (events.isEmpty()) {
            return;
        }

        for (OutboxEvent event : events) {
            try {
                byte[] avroPayload = event.getPayload();
                kafkaTemplate.send(event.getTopic(), avroPayload).get();
                log.info("сообщение отправлено в топик: {}, размер: {} bytes",
                    event.getTopic(), avroPayload.length);

                event.setStatus(Status.SENT);

            } catch (Exception e) {
                log.error("ошибка отправки в outbox с event id={}", event.getId(), e);
                handleFailure(event);
            }
        }
        repository.saveAll(events);
    }

    private void handleFailure(OutboxEvent event) {
        int retries = (event.getRetries() == null ? 0 : event.getRetries()) + 1;
        event.setRetries(retries);
        if (retries >= 3) {
            event.setStatus(Status.FAILED);
        } else {
            event.setStatus(Status.NEW);
        }
    }
}
