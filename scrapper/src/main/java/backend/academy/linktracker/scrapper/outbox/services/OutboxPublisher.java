package backend.academy.linktracker.scrapper.outbox.services;

import backend.academy.dto.requests.LinkUpdate;
import backend.academy.linktracker.scrapper.outbox.entity.OutboxEvent;
import backend.academy.linktracker.scrapper.outbox.enums.Status;
import backend.academy.linktracker.scrapper.outbox.repositories.OutboxRepository;
import backend.academy.linktracker.scrapper.serializers.MessageSerializer;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {
    private final MessageSerializer serializer;
    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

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
                LinkUpdate eventObj = objectMapper.readValue(event.getPayload(), LinkUpdate.class);
                byte[] payload = serializer.serialize(eventObj);
                kafkaTemplate.send(event.getTopic(), payload).get();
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
