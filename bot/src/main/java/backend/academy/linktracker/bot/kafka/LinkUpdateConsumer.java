package backend.academy.linktracker.bot.kafka;

import backend.academy.dto.requests.LinkUpdate;
import backend.academy.linktracker.bot.services.TelegramSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.generic.GenericRecord;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class LinkUpdateConsumer {
    private final TelegramSender telegramSender;

    @RetryableTopic(
        attempts = "${kafka.retry.topic.attempts:3}",
        backOff = @BackOff(delay = 2000),
        dltTopicSuffix = "-dlq"
    )
    @KafkaListener(topics = "link-updates", groupId = "bot-group")
    public void consume(GenericRecord record){
        log.info("Получено Avro сообщение: {}", record);
        process(record);
    }

    private void process(GenericRecord record){
        try {
            Long id = (Long) record.get("id");
            String url = record.get("url").toString();
            String description = record.get("description").toString();

            List<Long> chatIds = ((List<?>) record.get("chatIds"))
                .stream()
                .map(val -> (Long) val)
                .toList();

            for (Long chatId : chatIds) {
                log.info("Отправка уведомления в Telegram chatId={}, url={}, description={}",
                    chatId, url, description);

                telegramSender.sendMsg(chatId, description);
            }

        } catch (Exception e) {
            log.error("Ошибка обработки сообщения", e);
            throw e;
        }
    }
}
