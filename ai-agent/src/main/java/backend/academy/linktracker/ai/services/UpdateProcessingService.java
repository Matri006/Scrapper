package backend.academy.linktracker.ai.services;

import backend.academy.kafka.LinkUpdateEvent;
import backend.academy.linktracker.ai.interfaces.SummarizationInterface;
import backend.academy.linktracker.ai.producers.ProcessUpdatesKafkaProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateProcessingService {
    private final FilteringService filteringService;
    private final SummarizationInterface summarizationService;
    private final ProcessUpdatesKafkaProducer producer;

    public LinkUpdateEvent process(
        LinkUpdateEvent event
    ) {

        if (filteringService.shouldFilter(event)) {
            return null;
        }

        String processedText =
            summarizationService.summarize(
                event.getDescription()
            );

        return LinkUpdateEvent.newBuilder(event)
            .setDescription(processedText)
            .build();
    }
}
