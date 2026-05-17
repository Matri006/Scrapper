package backend.academy.linktracker.scrapper.services.senders;

import backend.academy.dto.requests.LinkUpdate;
import backend.academy.kafka.LinkUpdateEvent;
import backend.academy.linktracker.scrapper.outbox.entity.OutboxEvent;
import backend.academy.linktracker.scrapper.outbox.enums.Status;
import backend.academy.linktracker.scrapper.outbox.repositories.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@ConditionalOnProperty(name = "app.notification.transport", havingValue = "kafka")
@RequiredArgsConstructor
@Slf4j
public class OutboxWriter implements MessageSender {
    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;
    private final KafkaAvroSerializer avroSerializer = new KafkaAvroSerializer();

    {
        Map<String, Object> config = new HashMap<>();
        config.put("schema.registry.url", "http://localhost:8085");
        avroSerializer.configure(config, false);
    }

    @Override
    @Transactional
    public void send(LinkUpdate update) {
        try {
            LinkUpdateEvent avroEvent = LinkUpdateEvent.newBuilder()
                .setId(update.getId())
                .setUrl(update.getUrl())
                .setDescription(update.getDescription())
                .setAuthor(update.getAuthor())
                .setPriority(update.getPriority())
                .setChatIds(update.getChatIds())
                .build();
            byte[] avroBytes = avroSerializer.serialize("link.raw-updates", avroEvent);
            OutboxEvent event = OutboxEvent.builder()
                .topic("link.raw-updates")
                .payload(avroBytes)
                .status(Status.NEW)
                .retries(0)
                .createdAt(LocalDateTime.now())
                .build();

            repository.save(event);
            log.info("событие сохранено в Outbox ({} bytes)", avroBytes.length);

        } catch (Exception e) {
            log.error("Ошибка сохранения в Outbox", e);
            throw new RuntimeException(e);
        }
    }
}
