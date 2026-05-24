package backend.academy.linktracker.ai.services;

import backend.academy.linktracker.ai.config.AppConfig;
import backend.academy.linktracker.ai.enums.Priority;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PrioritizationServiceTest {
    @Test
    void shouldReturnHighPriority() {
        AppConfig config = new AppConfig();

        AppConfig.Prioritization p = new AppConfig.Prioritization();
        p.setHighKeywords(List.of("critical"));
        p.setLowKeywords(List.of("typo"));
        config.setPrioritization(p);

        PrioritizationService service = new PrioritizationService(config);

        Priority result = service.determinePriority("critical security fix");

        assertEquals(Priority.HIGH, result);
    }

    @Test
    void shouldReturnLowPriority() {
        AppConfig config = new AppConfig();

        AppConfig.Prioritization p = new AppConfig.Prioritization();
        p.setHighKeywords(List.of("critical"));
        p.setLowKeywords(List.of("typo"));
        config.setPrioritization(p);

        PrioritizationService service = new PrioritizationService(config);

        Priority result = service.determinePriority("fix typo in docs");

        assertEquals(Priority.LOW, result);
    }

    @Test
    void shouldReturnMediumPriority() {
        AppConfig config = new AppConfig();

        AppConfig.Prioritization p = new AppConfig.Prioritization();
        p.setHighKeywords(List.of("critical"));
        p.setLowKeywords(List.of("typo"));
        config.setPrioritization(p);

        PrioritizationService service = new PrioritizationService(config);

        Priority result = service.determinePriority("new feature added");

        assertEquals(Priority.MEDIUM, result);
    }
}
