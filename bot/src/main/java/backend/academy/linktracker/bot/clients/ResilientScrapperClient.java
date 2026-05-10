package backend.academy.linktracker.bot.clients;

import backend.academy.api.ScrapperApi;
import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.Optional;
import java.util.function.Supplier;

@Component
@Slf4j
public class ResilientScrapperClient implements ScrapperApi {
    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final Retry retry;
    private final CircuitBreaker circuitBreaker;

    public ResilientScrapperClient(RestTemplate restTemplate,
                                   @Value("${app.scrapper.base-url:http://localhost:8081}") String baseUrl,
                                   @Qualifier("scrapperRetry") Retry retry,
                                   @Qualifier("scrapperCircuitBreaker") CircuitBreaker circuitBreaker) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.retry = retry;
        this.circuitBreaker = circuitBreaker;
    }
    private <T> T executeWithResilience(Supplier<T> supplier) {
        Supplier<T> decorated = Retry.decorateSupplier(retry,
            CircuitBreaker.decorateSupplier(circuitBreaker, supplier));
        return decorated.get();
    }

    @Override
    public void registerChat(Long chatId) {
        String url = baseUrl + "/tg-chat/" + chatId;
        log.info("Зарегистрирован чат: POST {}", url);

        executeWithResilience(() -> {
            restTemplate.postForObject(url, null, Void.class);
            return null;
        });
    }

    @Override
    public void removeChat(Long chatId) {
        String url = baseUrl + "/tg-chat/" + chatId;
        log.info("Удалён чат: DELETE {}", url);

        executeWithResilience(() -> {
            restTemplate.delete(url);
            return null;
        });
    }

    @Override
    public ListLink getLinks(Long chatId, String tag, int page, int size) {
        String url = UriComponentsBuilder.fromUriString(baseUrl + "/links")
            .queryParam("page", page)
            .queryParam("size", size)
            .queryParamIfPresent("tag", Optional.ofNullable(tag))
            .build()
            .toUriString();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        log.info("Запрос ссылок: GET {}", url);

        return executeWithResilience(() -> {
            ResponseEntity<ListLink> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, ListLink.class);
            return response.getBody();
        });
    }

    @Override
    public AddLink addLink(Long chatId, AddLink request) {
        String url = baseUrl + "/links";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<AddLink> entity = new HttpEntity<>(request, headers);
        log.info("Добавлена ссылка: POST {}", url);

        return executeWithResilience(() -> {
            ResponseEntity<AddLink> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, AddLink.class);
            return response.getBody();
        });
    }

    @Override
    public void removeLink(Long chatId, RemoveLink request) {
        String url = baseUrl + "/links";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<RemoveLink> entity = new HttpEntity<>(request, headers);
        log.info("Удалена ссылка: DELETE {}", url);

        executeWithResilience(() -> {
            restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
            return null;
        });
    }
}
