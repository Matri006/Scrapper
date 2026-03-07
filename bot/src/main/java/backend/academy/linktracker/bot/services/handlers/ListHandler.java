package backend.academy.linktracker.bot.services.handlers;

import backend.academy.dto.responses.LinkResponse;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.services.TelegramSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@Slf4j
public class ListHandler extends Handler{

    private final RestClient scrapperClient;

    private static final String EMPTY_LIST_MSG = "У вас пока нет отслеживаемых ссылок";
    private static final String EMPTY_TAG_MSG = "Нет ссылок с тегом '%s'.";
    private static final String HEADER = "Ваши отслеживаемые ссылки:\n\n";
    private static final String LINK_FORMAT = "%d. Ссылка: %s\nТеги: %s\nОбновлено: %s\n\n";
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
        String tag = (args == null || args.trim().isEmpty()) ? null : args.trim();
        try {
            String uri = UriComponentsBuilder.fromPath("/links")
                .queryParamIfPresent("tag", java.util.Optional.ofNullable(tag))
                .build()
                .toUriString();
            log.info("Запрос к scrapper: {} для чата {}", uri, chatId);
            ListLink response = scrapperClient.get()
                .uri(uri)
                .header("Tg-Chat-Id", chatId.toString())
                .retrieve()
                .body(ListLink.class);
            if (response == null || response.getResponse() == null || response.getResponse().isEmpty()) {
                if (tag != null) {
                    sendMsg(chatId, String.format(EMPTY_TAG_MSG, tag));
                } else {
                    sendMsg(chatId, EMPTY_LIST_MSG);
                }
                return;
            }
            StringBuilder message = new StringBuilder(HEADER);
            if (tag != null) {
                message.append(String.format("Фильтр по тегу: %s\n\n", tag));
            }
            List<LinkResponse> links = response.getResponse();
            for (int i = 0; i < links.size(); i++) {
                LinkResponse link = links.get(i);
                String tags = (link.getTags() == null || link.getTags().isEmpty())
                    ? "`без тегов`"
                    : link.getTags().stream()
                    .map(t -> "`" + t + "`")
                    .reduce((t1, t2) -> t1 + ", " + t2)
                    .orElse("");
                String updatedAt = link.getUpdatedAt() != null
                    ? link.getUpdatedAt().format(DATE_FORMATTER)
                    : "не обновлялась";
                message.append(String.format(LINK_FORMAT,
                    i + 1,
                    link.getUrl(),
                    tags,
                    updatedAt));
            }
            sendMsg(chatId, message.toString());
        } catch (Exception e) {
            log.error("Ошибка при получении списка ссылок для чата {}: {}", chatId, e.getMessage(), e);
            sendMsg(chatId, "Произошла ошибка при получении списка ссылок. Попробуйте позже");
        }
    }

    @Override
    public boolean supports(BotState state) {
        return false;
    }
}
