package backend.academy.linktracker.ai.services;

import backend.academy.kafka.LinkUpdateEvent;
import backend.academy.linktracker.ai.config.AppConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FilteringServiceTest {

    private FilteringService service;

    @BeforeEach
    void setUp() {
        AppConfig config = new AppConfig();

        AppConfig.Filtering filtering = new AppConfig.Filtering();
        filtering.setStopWords(List.of("spam", "bitcoin"));
        filtering.setExcludedAuthors(List.of("bad-author"));
        filtering.setMinLength(10);

        config.setFiltering(filtering);

        service = new FilteringService(config);
    }

    @Test
    void shouldFilterByStopWord() {
        LinkUpdateEvent event =
            createEvent(
                "this message contains spam word",
                "good-author"
            );

        assertTrue(service.shouldFilter(event));
    }

    @Test
    void shouldFilterByExcludedAuthor() {
        LinkUpdateEvent event =
            createEvent(
                "this is normal message",
                "bad-author"
            );

        assertTrue(service.shouldFilter(event));
    }

    @Test
    void shouldFilterByMinLength() {
        LinkUpdateEvent event =
            createEvent(
                "short",
                "good-author"
            );

        assertTrue(service.shouldFilter(event));
    }

    @Test
    void shouldPassValidMessage() {
        LinkUpdateEvent event =
            createEvent(
                "this is valid long enough message",
                "good-author"
            );

        assertFalse(service.shouldFilter(event));
    }

    @Test
    void shouldNotFilterPriorityKeywords() {
        LinkUpdateEvent event =
            createEvent(
                "critical security vulnerability fixed",
                "good-author"
            );

        assertFalse(service.shouldFilter(event));
    }

    private LinkUpdateEvent createEvent(
        String description,
        String author
    ) {
        return LinkUpdateEvent.newBuilder()
            .setId(1L)
            .setUrl("https://github.com/test/repo")
            .setDescription(description)
            .setAuthor(author)
            .setPriority("LOW")
            .setChatIds(List.of(1126965098L))
            .build();
    }
}
