package backend.academy.linktracker.ai.consumers;

import backend.academy.kafka.LinkUpdateEvent;
import backend.academy.linktracker.ai.producers.ProcessUpdatesKafkaProducer;
import backend.academy.linktracker.ai.services.UpdateProcessingService;
import lombok.RequiredArgsConstructor;
import org.apache.avro.io.Decoder;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.specific.SpecificDatumReader;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RawUpdatesKafkaConsumer {
    private final UpdateProcessingService processingService;
    private final ProcessUpdatesKafkaProducer producer;

    @KafkaListener(
        topics = "link.raw-updates",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(ConsumerRecord<String, LinkUpdateEvent> record) {
        LinkUpdateEvent event = record.value();
        System.out.println(event);
        LinkUpdateEvent processedEvent = processingService.process(event);
        if (processedEvent != null) {
            producer.send(processedEvent);
        }
    }
}
