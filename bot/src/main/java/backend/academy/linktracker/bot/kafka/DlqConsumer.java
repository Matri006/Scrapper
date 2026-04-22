package backend.academy.linktracker.bot.kafka;

import backend.academy.dto.requests.LinkUpdate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DlqConsumer {
    @KafkaListener(topics = "link-updates-dlt", groupId = "bot-group")
    public void consumeDlq(LinkUpdate event){
        log.error("Новое сообщение в DLQ: {}", event);
        // todo действия с сообщениями
    }
}
