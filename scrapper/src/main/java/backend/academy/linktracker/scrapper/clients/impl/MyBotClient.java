package backend.academy.linktracker.scrapper.clients.impl;

import backend.academy.linktracker.scrapper.clients.BotClient;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.properties.BotProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class MyBotClient implements BotClient {
    private final RestClient restClient;
    private final BotProperties botProperties;

    public MyBotClient(@Qualifier("gitHubRestClient") RestClient restClient,
                       BotProperties properties) {
        this.restClient = restClient;
        this.botProperties = properties;
    }

    @Override
    public void sendUpdate(LinkUpdate update) {
        String url = botProperties.getBaseUrl() + "/updates";
        log.atInfo()
            .addKeyValue("url", url)
            .addKeyValue("linkId", update.getId())
            .addKeyValue("linkUrl", update.getUrl())
            .addKeyValue("chatsCount", update.getChatIds().size())
            .log("Отправка уведомления в бот");

        try {
            restClient.post()
                .uri(url)
                .body(update)
                .retrieve()
                .toBodilessEntity();
            log.atDebug()
                .addKeyValue("linkId", update.getId())
                .log("Уведомление успешно отправлено");
        } catch (Exception e) {
            log.atError()
                .addKeyValue("linkId", update.getId())
                .addKeyValue("error", e.getMessage())
                .log("Ошибка при отправке уведомления в бот");
        }
    }
}
