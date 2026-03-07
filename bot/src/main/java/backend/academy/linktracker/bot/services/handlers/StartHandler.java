package backend.academy.linktracker.bot.services.handlers;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.services.ScrapperService;
import backend.academy.linktracker.bot.services.TelegramSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class StartHandler extends Handler {
    private final ScrapperService scrapperService;

    public StartHandler(TelegramSender telegramSender, ScrapperService scrapperService) {
        super(telegramSender);
        this.scrapperService = scrapperService;
    }

    @Override
    public Commands getCommand() {
        return Commands.START;
    }

    @Override
    public void handle(Long chatId, String args) {
        sendMsg(chatId, Responses.START_RESPONSE.getAnswer());
        try {
            scrapperService.registerChat(chatId);
        } catch (Exception e) {
            log.error("Ошибка при регистрации чата в Scrapper", e);
        }
    }

    @Override
    public boolean supports(BotState state) {
        return false;
    }
}
