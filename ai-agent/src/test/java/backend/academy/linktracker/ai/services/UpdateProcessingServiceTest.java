package backend.academy.linktracker.ai.services;

import backend.academy.kafka.LinkUpdateEvent;
import backend.academy.linktracker.ai.interfaces.SummarizationInterface;
import backend.academy.linktracker.ai.producers.ProcessUpdatesKafkaProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class UpdateProcessingServiceTest {
    private FilteringService filteringService;
    private SummarizationInterface summarizationService;
    //private ProcessUpdatesKafkaProducer producer;
    private PrioritizationService prioritizationService;

    private UpdateProcessingService service;

    @BeforeEach
    void setUp() {
        filteringService = mock(FilteringService.class);
        summarizationService = mock(SummarizationInterface.class);
        //producer = mock(ProcessUpdatesKafkaProducer.class);
        prioritizationService = mock(PrioritizationService.class);


        service = new UpdateProcessingService(
            filteringService,
            summarizationService,
            //producer,
            prioritizationService
        );
    }

    @Test
    void shouldReturnNullWhenFiltered() {
        LinkUpdateEvent event =
            createEvent("text");

        when(filteringService.shouldFilter(event))
            .thenReturn(true);

        LinkUpdateEvent result =
            service.process(event);

        assertNull(result);

        verify(summarizationService, never())
            .summarize(any());
    }

    @Test
    void shouldProcessAndSummarizeMessage() {
        LinkUpdateEvent event =
            createEvent(
                "very long original text"
            );

        when(filteringService.shouldFilter(event))
            .thenReturn(false);

        when(summarizationService.summarize(
            event.getDescription()
        )).thenReturn("summary");

        LinkUpdateEvent result =
            service.process(event);

        assertNotNull(result);

        assertEquals(
            "summary",
            result.getDescription()
        );
    }

    private LinkUpdateEvent createEvent(
        String description
    ) {
        return LinkUpdateEvent.newBuilder()
            .setId(1L)
            .setUrl("https://github.com/test/repo")
            .setDescription(description)
            .setAuthor("author")
            .setPriority("LOW")
            .setChatIds(List.of(1L))
            .build();
    }
}
