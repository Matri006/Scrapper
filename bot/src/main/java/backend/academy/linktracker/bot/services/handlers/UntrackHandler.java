package backend.academy.linktracker.bot.services.handlers;

import backend.academy.dto.requests.RemoveLink;
import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.services.TelegramSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class UntrackHandler extends Handler {
    private final RestClient scrapperClient;

    private static final String REQUEST_LINK_MSG = "Отправьте ссылку, которую хотите перестать отслеживать:";
    private static final String SUCCESS_MSG = "Ссылка %s удалена из отслеживания.";
    private static final String NOT_FOUND_MSG = "Ссылка %s не найдена в вашем списке.";
    private static final String ERROR_MSG = "Произошла ошибка при удалении ссылки.";

    public UntrackHandler(TelegramSender telegramSender, @Value("${scrapper.base-url}") String scrapperBaseUrl) {
        super(telegramSender);
        this.scrapperClient = RestClient.create(scrapperBaseUrl);
    }

    @Override
    public Commands getCommand() {
        return Commands.UNTRACK;
    }

    @Override
    public void handle(Long chatId, String args) {
        if (args == null || args.trim().isEmpty()) {
            sendMsg(chatId, REQUEST_LINK_MSG);
            return;
        }
        String link = args.trim();
        try {
            String encodedLink = java.net.URLEncoder.encode(link, "UTF-8");
            scrapperClient.delete()
                .uri("/links?link=" + encodedLink)
                .header("Tg-Chat-Id", chatId.toString())
                .retrieve()
                .toBodilessEntity();
            sendMsg(chatId, String.format(SUCCESS_MSG, link));
        } catch (Exception e) {
            log.error("Ошибка при удалении ссылки", e);
            sendMsg(chatId, ERROR_MSG);
        }
    }

    @Override
    public boolean supports(BotState state) {
        return false;
    }
}
