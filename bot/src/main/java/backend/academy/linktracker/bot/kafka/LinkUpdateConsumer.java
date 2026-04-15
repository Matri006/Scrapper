package backend.academy.linktracker.bot.kafka;

import backend.academy.dto.requests.LinkUpdate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class LinkUpdateConsumer {
    @KafkaListener(topics = "link-updates", groupId = "bot-group")
    public void consume(String event){ // todo LinkUpdate
        log.info("Получено сообщение из Kafka: {}", event);
        // todo Telegram Notification send
        process(event);
    }

    private  static void process(String event){ // todo LinkUpdate
//        for(Long chatId : event.getChatIds()){
//
//        }
    }
}
