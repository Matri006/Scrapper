package backend.academy.linktracker.bot.services.handlers;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.services.StateService;
import backend.academy.linktracker.bot.services.TelegramSender;
import org.springframework.stereotype.Component;

@Component
public class CancelHandler extends Handler {
    private final StateService stateService;

    public CancelHandler(TelegramSender telegramSender, StateService stateService) {
        super(telegramSender);
        this.stateService = stateService;
    }

    @Override
    public Commands getCommand() {
        return Commands.CANCEL;
    }

    @Override
    public void handle(Long chatId, String args) {
        stateService.reset(chatId);
        sendMsg(chatId, Responses.CANCEL_RESPONSE.getAnswer());
    }

    @Override
    public boolean supports(BotState state) {
        return false;
    }
}
