package backend.academy.linktracker.bot.services;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.bot.clients.ScrapperClient;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class ScrapperService {
    private final ScrapperClient scrapperClient;

    public void registerChat(Long chatId) {
        log.atInfo()
                .setMessage("Зарегистрирован чат")
                .addKeyValue("chatId", chatId)
                .log();
        scrapperClient.registerChat(chatId);
    }

    public void removeChat(Long chatId) {
        log.atInfo().setMessage("Удалён чат").addKeyValue("chatId", chatId).log();
        scrapperClient.removeChat(chatId);
    }

    public ListLink getLinks(Long chatId, String tag) {
        log.atInfo()
                .setMessage("Получены ссылки для чата")
                .addKeyValue("chatId", chatId)
                .addKeyValue("tag", tag)
                .log();
        return scrapperClient.getLinks(chatId, tag, 10, 0);
    }

    public AddLink addLink(Long chatId, String url, List<String> tags) {
        log.atInfo()
                .setMessage("Добавлена ссылка")
                .addKeyValue("chatId", chatId)
                .addKeyValue("URL", url)
                .addKeyValue("tags", tags)
                .log();
        AddLink request = new AddLink(url, tags);
        return scrapperClient.addLink(chatId, request);
    }

    public void removeLink(Long chatId, String url) {
        log.atInfo()
                .setMessage("Удалена ссылка")
                .addKeyValue("chatId", chatId)
                .addKeyValue("URL", url)
                .log();
        RemoveLink request = new RemoveLink(url);
        scrapperClient.removeLink(chatId, request);
    }
}
