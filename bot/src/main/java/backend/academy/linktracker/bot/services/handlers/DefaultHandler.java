package backend.academy.linktracker.bot.services.handlers;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.services.TelegramSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DefaultHandler extends Handler {
    private static final String DEFAULT_RESPONSE = "Такой команды не существует!\nПожалуйста, повторите запрос";

    public DefaultHandler(TelegramSender telegramSender) {
        super(telegramSender);
    }

    @Override
    public Commands getCommand() {
        return null;
    }

    @Override
    public void handle(Long chatId, String args) {
        log.atInfo()
                .setMessage("Получена неизвестная команда")
                .addKeyValue("chatId", chatId)
                .log();
        sendMsg(chatId, DEFAULT_RESPONSE);
    }

    @Override
    public boolean supports(BotState state) {
        return false;
    }
}
