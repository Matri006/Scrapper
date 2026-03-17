package backend.academy.linktracker.bot.services.handlers;

import backend.academy.dto.requests.RemoveLink;
import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.enums.Types;
import backend.academy.linktracker.bot.services.StateService;
import backend.academy.linktracker.bot.services.TelegramSender;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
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
    private final StateService stateService;

    public UntrackHandler(
            TelegramSender telegramSender,
            StateService stateService,
            @Value("${scrapper.base-url}") String scrapperBaseUrl) {
        super(telegramSender);
        this.scrapperClient = RestClient.create(scrapperBaseUrl);
        this.stateService = stateService;
    }

    @Override
    public Commands getCommand() {
        return Commands.UNTRACK;
    }

    @Override
    public void handle(Long chatId, String args) {
        BotState currentState = stateService.getState(chatId);
        switch (currentState) {
            case IDLE:
                handleIdleState(chatId);
                break;
            case WAITING_UNTRACK_LINK:
                handleWaitingLinkState(chatId, args);
                break;
            default:
                handleDefaultState(chatId);
        }
    }

    private void handleIdleState(Long chatId) {
        stateService.setState(chatId, BotState.WAITING_UNTRACK_LINK);
        sendMsg(chatId, Responses.WAITING_LINK_MSG.getAnswer());
    }

    private void handleWaitingLinkState(Long chatId, String args) {
        String link = args.trim();
        if (isValidUrl(link)) {
            try {
                deleteLink(chatId, link);
                sendSuccessMessage(chatId, link);
            } catch (HttpClientErrorException.NotFound e) {
                sendMsg(chatId, String.format(Responses.LINK_NOT_FOUND_MSG.getAnswer(), link));
            } catch (Exception e) {
                log.error("Ошибка при удалении ссылки", e);
                sendMsg(chatId, Responses.ERROR_UNTRACK_MSG.getAnswer());
            } finally {
                stateService.reset(chatId);
            }
        } else {
            sendMsg(chatId, Responses.INVALID_URL_MSG.getAnswer());
        }
    }

    private void handleDefaultState(Long chatId) {
        stateService.reset(chatId);
        sendMsg(chatId, Responses.DEFAULT_ERROR_MSG.getAnswer());
    }

    private boolean isValidUrl(String url) {
        return url != null && (url.startsWith(Types.GITHUB.getName()) || url.startsWith(Types.STACKOVERFLOW.getName()));
    }

    private void deleteLink(Long chatId, String link) {
        RemoveLink request = new RemoveLink(link);
        scrapperClient
                .delete()
                .uri("/links")
                .header("Tg-Chat-Id", chatId.toString())
                .httpRequest(httpRequest -> {
                    try {
                        ObjectMapper mapper = new ObjectMapper();
                        String json = mapper.writeValueAsString(request);
                        httpRequest.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                        httpRequest.getBody().write(json.getBytes(StandardCharsets.UTF_8));
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to write request body", e);
                    }
                })
                .retrieve()
                .toBodilessEntity();
    }

    private void sendSuccessMessage(Long chatId, String link) {
        sendMsg(chatId, String.format(Responses.SUCCESS_UNTRACK_MSG.getAnswer(), link));
    }

    @Override
    public boolean supports(BotState state) {
        return state == BotState.WAITING_UNTRACK_LINK;
    }
}
