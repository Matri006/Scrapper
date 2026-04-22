package backend.academy.linktracker.scrapper.outbox.services;

import backend.academy.linktracker.scrapper.outbox.entity.OutboxEvent;
import backend.academy.linktracker.scrapper.outbox.enums.Status;
import backend.academy.linktracker.scrapper.outbox.repositories.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher { // todo посмотреть что тут с многопоточкой
    private final OutboxRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 5000)
    public void publish() {
        List<OutboxEvent> events =
            repository.findTop100ByStatusOrderByCreatedAtAsc(Status.NEW);
        if (events.isEmpty()) {
            return;
        }
        for (OutboxEvent event : events) {
            event.setStatus(Status.PROCESSING);
        }
        repository.saveAll(events);
        for (OutboxEvent event : events) {
            try {
                kafkaTemplate.send(event.getTopic(), event.getPayload()).get();
                event.setStatus(Status.SENT);
            } catch (Exception e) {
                log.error("Outbox publish failed id={}", event.getId(), e);
                int retries = event.getRetries() == null ? 0 : event.getRetries();
                retries++;
                event.setRetries(retries);
                event.setStatus(retries > 3 ? Status.FAILED : Status.NEW);
            }
        }
        repository.saveAll(events);
    }
}
