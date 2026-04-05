package backend.academy.linktracker.bot.clients;

import backend.academy.api.ScrapperApi;
import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
        String url = baseUrl + "/tg-chat/" + chatId;
        log.info("Зарегистрирован чат: POST {}", url);
        restTemplate.postForObject(url, null, Void.class);
    }

    @Override
    public void removeChat(Long chatId) {
        String url = baseUrl + "/tg-chat/" + chatId;
        log.info("Удалён чат: DELETE {}", url);
        restTemplate.delete(url);
    }

    @Override
    public ListLink getLinks(Long chatId, String tag, int page, int size) {
        String url = UriComponentsBuilder.fromUriString(baseUrl + "/links")
            .queryParam("page", page)
            .queryParam("size", size)
            .queryParamIfPresent("tag", java.util.Optional.ofNullable(tag))
            .build()
            .toUriString();
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        log.info("Запрос ссылок: GET {}", url);

        ResponseEntity<ListLink> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            entity,
            ListLink.class
        );

        return response.getBody();
    }

    @Override
    public AddLink addLink(Long chatId, AddLink request) {
        String url = baseUrl + "/links";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<AddLink> entity = new HttpEntity<>(request, headers);

        log.info("Добавлена ссылка: POST {}", url);

        ResponseEntity<AddLink> response = restTemplate.exchange(
            url,
            HttpMethod.POST,
            entity,
            AddLink.class
        );

        return response.getBody();
    }

    @Override
    public void removeLink(Long chatId, RemoveLink request) {
        String url = baseUrl + "/links";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<RemoveLink> entity = new HttpEntity<>(request, headers);

        log.info("Удалена ссылка: DELETE {}", url);

        restTemplate.exchange(
            url,
            HttpMethod.DELETE,
            entity,
            Void.class
        );
    }
}
