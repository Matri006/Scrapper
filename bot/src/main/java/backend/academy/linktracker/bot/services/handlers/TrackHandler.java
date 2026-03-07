package backend.academy.linktracker.bot.services.handlers;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.responses.LinkResponse;
import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.services.StateService;
import backend.academy.linktracker.bot.services.TelegramSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class TrackHandler extends Handler {
    private final StateService stateService;
    private final RestClient scrapperClient;

    private static final String AWAITING_LINK_MSG = "Отправьте ссылку, которую хотите отслеживать:";
    private static final String AWAITING_TAGS_MSG = "Отправьте теги через запятую (или отправьте '-' если теги не нужны):";
    private static final String CANCEL_MSG = "Отслеживание ссылки отменено.";
    private static final String SUCCESS_MSG = "Ссылка %s успешно добавлена в отслеживание с тегами: %s";
    private static final String ALREADY_TRACKING_MSG = "Ссылка %s уже отслеживается!";
    private static final String ERROR_MSG = "Произошла ошибка при добавлении ссылки. Попробуйте позже.";

    public TrackHandler(TelegramSender telegramSender, StateService stateService, @Value("${scrapper.base-url}") String scrapperBaseUrl) {
        super(telegramSender);
        this.stateService = stateService;
        this.scrapperClient = RestClient.create(scrapperBaseUrl);
    }

    @Override
    public Commands getCommand() {
        return Commands.TRACK;
    }

    @Override
    public void handle(Long chatId, String args) {
        BotState currentState = stateService.getState(chatId);

        switch (currentState) {
            case IDLE:
                stateService.setState(chatId, BotState.WAITING_LINK);
                sendMsg(chatId, AWAITING_LINK_MSG);
                break;

            case WAITING_LINK:
                String link = args.trim();
                if (isValidUrl(link)) {
                    stateService.setLink(chatId, link);
                    stateService.setState(chatId, BotState.WAITING_TAGS);
                    sendMsg(chatId, AWAITING_TAGS_MSG);
                } else {
                    sendMsg(chatId, "Некорректная ссылка. Попробуйте снова:");
                }
                break;

            case WAITING_TAGS:
                String tagsInput = args.trim();
                List<String> tags = parseTags(tagsInput);
                String pendingLink = stateService.getLink(chatId);

                try {
                    AddLink request = new AddLink(pendingLink, tags);
                    LinkResponse response = scrapperClient.post()
                        .uri("/links")
                        .header("Tg-Chat-Id", chatId.toString())
                        .body(request)
                        .retrieve()
                        .body(LinkResponse.class);

                    sendMsg(chatId, String.format(SUCCESS_MSG, pendingLink,
                        tags.isEmpty() ? "без тегов" : String.join(", ", tags)));

                } catch (HttpClientErrorException.Conflict e) {
                    sendMsg(chatId, String.format(ALREADY_TRACKING_MSG, pendingLink));
                } catch (Exception e) {
                    log.error("Ошибка при добавлении ссылки", e);
                    sendMsg(chatId, ERROR_MSG);
                } finally {
                    stateService.reset(chatId);
                }
                break;

            default:
                stateService.reset(chatId);
                sendMsg(chatId, "Произошла ошибка. Начните заново с /track");
        }
    }

    @Override
    public boolean supports(BotState state) {
        return state == BotState.WAITING_LINK || state == BotState.WAITING_TAGS;
    }

    private boolean isValidUrl(String url) {
        return url != null && (url.startsWith("https://github.com/") ||
            url.startsWith("https://stackoverflow.com/"));
    }

    private List<String> parseTags(String tagsInput) {
        if (tagsInput == null || tagsInput.trim().isEmpty() || tagsInput.equals("-")) {
            return List.of();
        }
        return Arrays.stream(tagsInput.split(","))
            .map(String::trim)
            .filter(tag -> !tag.isEmpty())
            .collect(Collectors.toList());
    }
}
