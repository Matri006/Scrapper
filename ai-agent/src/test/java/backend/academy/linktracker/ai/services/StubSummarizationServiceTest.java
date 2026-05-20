package backend.academy.linktracker.ai.services;

import backend.academy.linktracker.ai.config.AppConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StubSummarizationServiceTest {
    private StubSummarizationService service;

    @BeforeEach
    void setUp() {
        AppConfig config = new AppConfig();

        AppConfig.Summarization summarization =
            new AppConfig.Summarization();

        summarization.setThreshold(20);

        config.setSummarization(summarization);

        service = new StubSummarizationService(config);
    }

    @Test
    void shouldSummarizeLongText() {
        String text =
            "this is very long message for summarization test";

        String result = service.summarize(text);

        assertEquals(
            "this is very long me...",
            result
        );
    }

    @Test
    void shouldReturnShortTextWithoutChanges() {
        String text = "short text";

        String result = service.summarize(text);

        assertEquals(text, result);
    }
}
