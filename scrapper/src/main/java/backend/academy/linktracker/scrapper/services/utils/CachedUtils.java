package backend.academy.linktracker.scrapper.services.utils;

import backend.academy.dto.responses.ListLink;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CachedUtils {
    private final ObjectMapper objectMapper;
    public String serialize(ListLink response) {
        try {
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public ListLink deserialize(String json) {
        try {
            return objectMapper.readValue(json, ListLink.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
