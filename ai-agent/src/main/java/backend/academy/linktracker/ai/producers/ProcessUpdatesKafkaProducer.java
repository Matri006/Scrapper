package backend.academy.linktracker.ai.producers;

import backend.academy.kafka.LinkUpdateEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProcessUpdatesKafkaProducer {
    private final KafkaTemplate<String, LinkUpdateEvent> kafkaTemplate;

    public void send(LinkUpdateEvent update) {
        kafkaTemplate.send(
            "link.processed-updates",
            update
        );
    }
}
