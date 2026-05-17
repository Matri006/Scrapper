package backend.academy.linktracker.ai.services;

import backend.academy.linktracker.ai.config.AppConfig;
import backend.academy.linktracker.ai.interfaces.SummarizationInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StubSummarizationService implements SummarizationInterface {
    private final AppConfig properties;
    @Override
    public String summarize(String text) {
        int threshold = properties.getSummarization().getThreshold();

        if (text.length() <= threshold) {
            return text;
        }

        return text.substring(0, threshold) + "...";
    }
}
