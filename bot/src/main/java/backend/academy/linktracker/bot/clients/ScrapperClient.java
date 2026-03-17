package backend.academy.linktracker.bot.clients;

import backend.academy.api.ScrapperApi;
import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScrapperClient implements ScrapperApi {
    private final RestTemplate restTemplate;

    @Value("${app.scrapper.base-url:http://localhost:8081}")
    private String baseUrl;

    @Override
    public void registerChat(Long chatId) {
        String url = getFullUrl("/api/scrapper/register-chat/" + chatId);
        log.info("Зарегистрирован чат: POST {}", url);
        restTemplate.postForObject(url, null, Void.class);
    }

    @Override
    public void removeChat(Long chatId) {
        String url = getFullUrl("/api/scrapper/remove-chat/" + chatId);
        log.info("Удалён чат: DELETE {}", url);
        restTemplate.delete(url);
    }

    @Override
    public ListLink getLinks(Long chatId, String tag) {
        String url = UriComponentsBuilder.fromUriString(getFullUrl("/api/scrapper/get-links"))
                .queryParam("chatId", chatId)
                .queryParamIfPresent("tag", Optional.ofNullable(tag))
                .build()
                .toUriString();

        log.info("Получены ссылки: GET {}", url);
        return restTemplate.getForObject(url, ListLink.class);
    }

    @Override
    public AddLink addLink(Long chatId, AddLink request) {
        String url = getFullUrl("/api/scrapper/add-link?chatId=" + chatId);
        log.info("Добавлена ссылка: POST {} с запросом {}", url, request);
        return restTemplate.postForObject(url, request, AddLink.class);
    }

    @Override
    public void removeLink(Long chatId, RemoveLink request) {
        String url = getFullUrl("/api/scrapper/remove-link?chatId=" + chatId);
        log.info("Удалена ссылка: DELETE {} with request {}", url, request);
        restTemplate.delete(url, request);
    }

    private String getFullUrl(String path) {
        return baseUrl + path;
    }
}
