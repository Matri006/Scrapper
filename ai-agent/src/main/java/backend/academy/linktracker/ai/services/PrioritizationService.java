package backend.academy.linktracker.ai.services;

import backend.academy.linktracker.ai.config.AppConfig;
import backend.academy.linktracker.ai.enums.Priority;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PrioritizationService {
    private final AppConfig config;

    public Priority determinePriority(String text){
        String lowerText = text.toLowerCase();
        if(contains(lowerText, config.getPrioritization().getHighKeywords())){
            return Priority.HIGH;
        } else if(contains(lowerText, config.getPrioritization().getLowKeywords())){
            return Priority.LOW;
        } else return Priority.MEDIUM;
    }

    private static boolean contains(String text, List<String> keys){
        return keys.stream().anyMatch(text::contains);
    }
}
