package backend.academy.linktracker.scrapper.services.senders;

import backend.academy.dto.requests.LinkUpdate;
import backend.academy.linktracker.scrapper.outbox.entity.OutboxEvent;
import backend.academy.linktracker.scrapper.outbox.repositories.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.apache.avro.Schema;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.time.LocalDateTime;

@Service
@ConditionalOnProperty(name = "app.notification.transport", havingValue = "kafka", matchIfMissing = true)
@RequiredArgsConstructor
public class KafkaNotificationSender {
    private final KafkaTemplate<String, String > kafkaTemplate;
    public void send(String topic, String payload){
       kafkaTemplate.send(topic, payload);
    }
 }
