package backend.academy.linktracker.bot.kafka;

import backend.academy.kafka.LinkUpdateEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DlqConsumer {
    @KafkaListener(topics = "link-updates-dlq", groupId = "bot-group")
    public void consumeDlq(String message){
        log.error("Новое сообщение в DLQ: {}", message);
    }
}
