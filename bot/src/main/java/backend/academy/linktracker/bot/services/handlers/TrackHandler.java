package backend.academy.linktracker.bot.services.handlers;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.responses.LinkResponse;
import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.enums.Types;
import backend.academy.linktracker.bot.services.StateService;
import backend.academy.linktracker.bot.services.TelegramSender;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class TrackHandler extends Handler {
    private final StateService stateService;
    private final RestClient scrapperClient;

    public TrackHandler(
            TelegramSender telegramSender,
            StateService stateService,
            @Value("${scrapper.base-url}") String scrapperBaseUrl) {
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
                handleIdleState(chatId);
                break;
            case WAITING_LINK:
                handleWaitingLinkState(chatId, args);
                break;
            case WAITING_TAGS:
                handleWaitingTagsState(chatId, args);
                break;
            default:
                handleDefaultState(chatId);
        }
    }

    @Override
    public boolean supports(BotState state) {
        return state == BotState.WAITING_LINK || state == BotState.WAITING_TAGS;
    }

    private boolean isValidUrl(String url) {
        return url != null && (url.startsWith(Types.GITHUB.getName()) || url.startsWith(Types.STACKOVERFLOW.getName()));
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

    private void handleIdleState(Long chatId) {
        stateService.setState(chatId, BotState.WAITING_LINK);
        sendMsg(chatId, Responses.WAITING_LINK_MSG.getAnswer());
    }

    private void handleWaitingLinkState(Long chatId, String args) {
        String link = args.trim();
        if (isValidUrl(link)) {
            stateService.setLink(chatId, link);
            stateService.setState(chatId, BotState.WAITING_TAGS);
            sendMsg(chatId, Responses.WAITING_TAGS_MSG.getAnswer());
        } else {
            sendMsg(chatId, Responses.INVALID_URL_MSG.getAnswer());
        }
    }

    private void handleWaitingTagsState(Long chatId, String args) {
        List<String> tags = parseTags(args.trim());
        String pendingLink = stateService.getLink(chatId);

        try {
            addLink(chatId, pendingLink, tags);
            sendSuccessMessage(chatId, pendingLink, tags);
        } catch (HttpClientErrorException.Conflict e) {
            sendMsg(chatId, String.format(Responses.ALREADY_TRACKING_MSG.getAnswer(), pendingLink));
        } catch (Exception e) {
            log.error("Ошибка при добавлении ссылки", e);
            sendMsg(chatId, Responses.ERROR_MSG.getAnswer());
        } finally {
            stateService.reset(chatId);
        }
    }

    private void handleDefaultState(Long chatId) {
        stateService.reset(chatId);
        sendMsg(chatId, Responses.DEFAULT_ERROR_MSG.getAnswer());
    }

    private void addLink(Long chatId, String link, List<String> tags) {
        AddLink request = new AddLink(link, tags);
        scrapperClient
                .post()
                .uri("/links")
                .header("Tg-Chat-Id", chatId.toString())
                .body(request)
                .retrieve()
                .body(LinkResponse.class);
    }

    private void sendSuccessMessage(Long chatId, String link, List<String> tags) {
        String tagsText = tags.isEmpty() ? "без тегов" : String.join(", ", tags);
        sendMsg(chatId, String.format(Responses.SUCCESS_MSG.getAnswer(), link, tagsText));
    }
}
