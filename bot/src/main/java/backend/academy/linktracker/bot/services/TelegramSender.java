package backend.academy.linktracker.bot.services;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramSender {
    private final TelegramBot telegramBot;

    public void sendMsg(Long chatId, String msg) {
        SendMessage request = new SendMessage(chatId, msg);
        try {
            telegramBot.execute(request);
            log.atDebug()
                    .setMessage("Сообщение успешно отправлено")
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("messageLength", msg.length())
                    .addKeyValue("messagePreview", msg.substring(0, Math.min(msg.length(), 50)))
                    .log();
        } catch (Exception e) {
            log.atError()
                    .setMessage("Ошибка при отправке сообщения")
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("errorType", e.getClass().getSimpleName())
                    .addKeyValue("errorMessage", e.getMessage())
                    .log();
        }
    }
}
