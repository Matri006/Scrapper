package backend.academy.linktracker.scrapper.outbox.services;

import backend.academy.dto.requests.LinkUpdate;
import backend.academy.linktracker.scrapper.outbox.entity.OutboxEvent;
import backend.academy.linktracker.scrapper.outbox.enums.Status;
import backend.academy.linktracker.scrapper.outbox.repositories.OutboxRepository;
import backend.academy.linktracker.scrapper.serializers.MessageSerializer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher { // todo посмотреть что тут с многопоточкой
    private final MessageSerializer serializer;
    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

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
                LinkUpdate eventObj = objectMapper.readValue(event.getPayload(), LinkUpdate.class);
                byte[] payload = serializer.serialize(eventObj);
                kafkaTemplate.send(event.getTopic(), payload);
                //kafkaTemplate.send(event.getTopic(), event.getPayload()).get();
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
