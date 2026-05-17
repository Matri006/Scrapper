package backend.academy.linktracker.ai.services;

import backend.academy.kafka.LinkUpdateEvent;
import backend.academy.linktracker.ai.config.AppConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FilteringService {
    private final AppConfig config;

    public boolean shouldFilter(LinkUpdateEvent update) {
        String text = update.getDescription().toLowerCase();
        boolean containsStopWord =
            config.getFiltering()
                .getStopWords()
                .stream()
                .anyMatch(text::contains);

        boolean excludedAuthor =
            config.getFiltering()
                .getExcludedAuthors()
                .contains(update.getAuthor());

        boolean tooShort =
            text.length()
                < config.getFiltering().getMinLength();

        return containsStopWord
            || excludedAuthor
            || tooShort;
    }
}
