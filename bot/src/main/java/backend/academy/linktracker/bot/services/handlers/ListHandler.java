package backend.academy.linktracker.bot.services.handlers;

import backend.academy.dto.responses.LinkResponse;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.services.TelegramSender;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@Slf4j
public class ListHandler extends Handler {

    private final RestClient scrapperClient;

    private static final String LINK_FORMAT = "%d. Ссылка: %s%nТеги: %s%nОбновлено: %s%n%n";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public ListHandler(TelegramSender telegramSender, @Value("${scrapper.base-url}") String scrapperBaseUrl) {
        super(telegramSender);
        this.scrapperClient = RestClient.builder().baseUrl(scrapperBaseUrl).build();
    }

    @Override
    public Commands getCommand() {
        return Commands.LIST;
    }

    @Override
    public void handle(Long chatId, String args) {
        String tag = parseTag(args);
        try {
            ListLink response = fetchLinks(chatId, tag);
            if (isResponseEmpty(response)) {
                sendEmptyListMessage(chatId, tag);
                return;
            }
            String message = buildLinksMessage(response, tag);
            sendMsg(chatId, message);

        } catch (Exception e) {
            handleError(chatId, e);
        }
    }

    @Override
    public boolean supports(BotState state) {
        return false;
    }

    private String parseTag(String args) {
        return (args == null || args.trim().isEmpty()) ? null : args.trim();
    }

    private ListLink fetchLinks(Long chatId, String tag) {
        String uri = UriComponentsBuilder.fromPath("/links")
                .queryParamIfPresent("tag", java.util.Optional.ofNullable(tag))
                .build()
                .toUriString();

        log.info("Запрос к scrapper: {} для чата {}", uri, chatId);

        return scrapperClient
                .get()
                .uri(uri)
                .header("Tg-Chat-Id", chatId.toString())
                .retrieve()
                .body(ListLink.class);
    }

    private boolean isResponseEmpty(ListLink response) {
        return response == null
                || response.getResponse() == null
                || response.getResponse().isEmpty();
    }

    private void sendEmptyListMessage(Long chatId, String tag) {
        String message = (tag != null)
                ? String.format(Responses.EMPTY_TAG_RESPONSE.getAnswer(), tag)
                : Responses.EMPTY_LIST_RESPONSE.getAnswer();
        sendMsg(chatId, message);
    }

    private String buildLinksMessage(ListLink response, String tag) {
        StringBuilder message = new StringBuilder(Responses.HEADER_RESPONSE.getAnswer());

        if (tag != null) {
            message.append(String.format(Responses.FILTER_RESPONSE.getAnswer(), tag));
        }

        List<LinkResponse> links = response.getResponse();
        for (int i = 0; i < links.size(); i++) {
            message.append(formatLink(links.get(i), i));
        }

        return message.toString();
    }

    private String formatLink(LinkResponse link, int index) {
        String tags = formatTags(link.getTags());
        String updatedAt = formatUpdatedAt(link.getUpdatedAt());

        return String.format(LINK_FORMAT, index + 1, link.getUrl(), tags, updatedAt);
    }

    private String formatTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return Responses.NO_TAG_RESPONSE.getAnswer();
        }
        return tags.stream()
                .map(t -> "`" + t + "`")
                .reduce((t1, t2) -> t1 + ", " + t2)
                .orElse("");
    }

    private String formatUpdatedAt(LocalDateTime updatedAt) {
        return updatedAt != null ? updatedAt.format(DATE_FORMATTER) : Responses.NO_UPDATES_RESPONSE.getAnswer();
    }

    private void handleError(Long chatId, Exception e) {
        log.error("Ошибка при получении списка ссылок для чата {}:", chatId, e);
        sendMsg(chatId, Responses.ERROR_RESPONSE.getAnswer());
    }
}
