package backend.academy.linktracker.scrapper.clients.impl;

import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.dto.StackOverflowResponse;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.Optional;

@Component
@Slf4j
public class MyStackOverFlowClient implements StackOverflowClient {
    private final RestClient restClient;
    private final StackoverflowProperties stackoverflowProperties;

    public MyStackOverFlowClient(@Qualifier("stackOverFlowRestClient") RestClient restClient,
                          StackoverflowProperties properties) {
        this.restClient = restClient;
        this.stackoverflowProperties = properties;
    }

    @Override
    public Optional<StackOverflowResponse> fetchQuestion(Long id) {
        String url = UriComponentsBuilder.fromUriString("https://api.stackexchange.com/2.3")
            .path("/questions/{questionId}")
            .queryParam("site", "stackoverflow")
            .queryParam("key", stackoverflowProperties.getKey())
            .queryParam("access_token", stackoverflowProperties.getAccessToken())
            .queryParam("filter", "withbody")
            .buildAndExpand(id)
            .toUriString();
        log.atDebug()
            .addKeyValue("url", url)
            .addKeyValue("questionId", id)
            .log("Запрос к StackOverflow API");
        try{
            StackOverflowResponse response = restClient.get()
                .uri(url)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    log.atWarn()
                        .addKeyValue("status", res.getStatusCode())
                        .addKeyValue("questionId", id)
                        .log("Вопрос не найден");
                })
                .body(StackOverflowResponse.class);
            return Optional.ofNullable(response);
        } catch (Exception e){
            log.atError()
                .addKeyValue("questionId", id)
                .addKeyValue("error", e.getMessage())
                .log("Ошибка при запросе к StackOverflow API");
            return Optional.empty();
        }
    }
}
