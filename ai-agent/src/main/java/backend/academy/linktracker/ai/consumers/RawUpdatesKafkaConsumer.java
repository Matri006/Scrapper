package backend.academy.linktracker.ai.consumers;

import backend.academy.kafka.LinkUpdateEvent;
import backend.academy.linktracker.ai.services.GroupingService;
import backend.academy.linktracker.ai.services.UpdateProcessingService;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RawUpdatesKafkaConsumer {
    private final UpdateProcessingService processingService;
    private final GroupingService groupingService;

    @KafkaListener(
        topics = "link.raw-updates",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(ConsumerRecord<String, LinkUpdateEvent> record) {
        LinkUpdateEvent event = record.value();
        System.out.println(event);
        LinkUpdateEvent processedEvent = processingService.process(event);
        if (processedEvent != null) {
            groupingService.add(processedEvent);
        }
    }
}
