package backend.academy.linktracker.bot.kafka;

import backend.academy.kafka.LinkUpdateEvent;
import backend.academy.linktracker.bot.services.TelegramSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class LinkUpdateConsumer {
    private final TelegramSender telegramSender;

    @RetryableTopic(
        attempts = "${kafka.retry.topic.attempts:3}",
        backOff = @BackOff(delay = 2000), // todo сделать через конфиг
        topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE
    )
    @KafkaListener(topics = "link-updates", groupId = "bot-group")
    public void consume(LinkUpdateEvent event){
        log.info("Получено Avro сообщение: {}", event);
        for(Long chatId : event.getChatIds()){
            telegramSender.sendMsg(chatId, event.getDescription());
        }
    }
}
