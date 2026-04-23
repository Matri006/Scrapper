package backend.academy.linktracker.scrapper.serializers;

import backend.academy.dto.requests.LinkUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@ConditionalOnProperty(name = "app.kafka.mode", havingValue = "json")
@RequiredArgsConstructor
public class JsonSerializer implements MessageSerializer{

    private final ObjectMapper objectMapper;
    @Override
    public byte[] serialize(LinkUpdate event) {
        try {
            return objectMapper.writeValueAsBytes(event);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
