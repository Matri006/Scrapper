package backend.academy.linktracker.scrapper.services.senders;

import backend.academy.dto.requests.LinkUpdate;
import lombok.RequiredArgsConstructor;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.notification.transport", havingValue = "kafka")
@ConditionalOnProperty(name = "app.kafka.mode", havingValue = "avro")
@RequiredArgsConstructor
public class KafkaAvroMessageSender implements MessageSender{
    private final KafkaTemplate<String, GenericRecord> kafkaTemplate;
    private final Schema schema;

    @Override
    public void send(LinkUpdate update) {
        GenericRecord record = new GenericData.Record(schema);
        record.put("id", update.getId());
        record.put("url", update.getUrl());
        record.put("description", update.getDescription());
        record.put("chatIds", update.getChatIds());
        kafkaTemplate.send("link-updates", record);
    }
}
