package backend.academy.linktracker.ai.services;

import backend.academy.kafka.LinkUpdateEvent;
import backend.academy.linktracker.ai.config.AppConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FilteringServiceTest {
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

        boolean result = service.shouldFilter(event);

        assertTrue(result);
    }

    @Test
    void shouldFilterByExcludedAuthor() {
        LinkUpdateEvent event =
            createEvent(
                "this is normal message",
                "bad-author"
            );

        boolean result = service.shouldFilter(event);

        assertTrue(result);
    }

    @Test
    void shouldFilterByMinLength() {
        LinkUpdateEvent event =
            createEvent(
                "short",
                "good-author"
            );

        boolean result = service.shouldFilter(event);

        assertTrue(result);
    }

    @Test
    void shouldPassValidMessage() {
        LinkUpdateEvent event =
            createEvent(
                "this is valid long enough message",
                "good-author"
            );

        boolean result = service.shouldFilter(event);

        assertFalse(result);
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
