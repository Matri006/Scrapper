package backend.academy.linktracker.bot.services.handlers;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.services.TelegramSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public abstract class Handler {

    private final TelegramSender telegramSender;

    public abstract Commands getCommand();

    public abstract void handle(Long chatId, String args);

    public void sendMsg(Long chatId, String msg) {
        telegramSender.sendMsg(chatId, msg);
    }

    public boolean isSupport(BotState state) {
        return false;
    }

    public abstract boolean supports(BotState state);
}
