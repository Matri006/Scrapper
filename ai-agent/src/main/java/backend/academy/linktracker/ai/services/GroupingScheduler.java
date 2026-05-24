package backend.academy.linktracker.ai.services;

import backend.academy.linktracker.ai.producers.ProcessUpdatesKafkaProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GroupingScheduler {
    private final GroupingService groupingService;
    private final ProcessUpdatesKafkaProducer producer;

    @Scheduled(
        fixedDelayString = "${app.grouping.window-ms}"
    )
    public void flush() {
        groupingService.flush()
            .forEach(producer::send);
    }
}
