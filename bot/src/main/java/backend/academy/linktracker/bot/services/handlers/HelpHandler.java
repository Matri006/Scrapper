package backend.academy.linktracker.bot.services.handlers;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.services.TelegramSender;
import org.springframework.stereotype.Component;

@Component
public class HelpHandler extends Handler {

    public HelpHandler(TelegramSender telegramSender) {
        super(telegramSender);
    }

    @Override
    public Commands getCommand() {
        return Commands.HELP;
    }

    @Override
    public void handle(Long chatId, String args) {
        sendMsg(chatId, Responses.HELP_RESPONSE.getAnswer());
    }

    @Override
    public boolean supports(BotState state) {
        return false;
    }
}
