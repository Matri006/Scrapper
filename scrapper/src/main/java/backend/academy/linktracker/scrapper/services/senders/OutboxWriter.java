package backend.academy.linktracker.scrapper.services.senders;

import backend.academy.dto.requests.LinkUpdate;
import backend.academy.linktracker.scrapper.outbox.entity.OutboxEvent;
import backend.academy.linktracker.scrapper.outbox.enums.Status;
import backend.academy.linktracker.scrapper.outbox.repositories.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@ConditionalOnProperty(name = "app.notification.transport", havingValue = "kafka")
@ConditionalOnProperty(name = "app.kafka.mode", havingValue = "outbox")
@RequiredArgsConstructor
public class OutboxWriter implements MessageSender {
    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void send(LinkUpdate update) {
        try {
            OutboxEvent event = OutboxEvent.builder()
                .topic("link-updates")
                .payload(objectMapper.writeValueAsString(update))
                .status(Status.NEW)
                .retries(0)
                .createdAt(LocalDateTime.now())
                .build();

            repository.save(event);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
