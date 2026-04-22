package backend.academy.linktracker.scrapper.services.senders;

import backend.academy.dto.requests.LinkUpdate;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.notification.transport", havingValue = "kafka")
@ConditionalOnProperty(name = "app.kafka.mode", havingValue = "json")
@RequiredArgsConstructor
public class KafkaJsonMessageSender implements MessageSender{
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void send(LinkUpdate update) {
        try {
            String payload = objectMapper.writeValueAsString(update);
            kafkaTemplate.send("link-updates", payload);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
