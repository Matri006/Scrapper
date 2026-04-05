package backend.academy.linktracker.scrapper.clients.impl;

import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.dto.StackOverflowResponse;
import backend.academy.linktracker.scrapper.dto.responses.StackOverflowAnswerResponse;
import backend.academy.linktracker.scrapper.dto.responses.StackOverflowCommentResponse;
import backend.academy.linktracker.scrapper.dto.responses.wrappers.StackOverflowCommentWrapper;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import backend.academy.linktracker.scrapper.dto.responses.wrappers.*;

@Component
@Slf4j
public class MyStackOverFlowClient implements StackOverflowClient {
    private final RestClient restClient;
    private final StackoverflowProperties stackoverflowProperties;

    public MyStackOverFlowClient(
            @Qualifier("stackOverFlowRestClient") RestClient restClient, StackoverflowProperties properties) {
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
        log.atDebug().addKeyValue("url", url).addKeyValue("questionId", id).log("Запрос к StackOverflow API");
        try {
            StackOverflowResponse response = restClient
                    .get()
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
        } catch (Exception e) {
            log.atError()
                    .addKeyValue("questionId", id)
                    .addKeyValue("error", e.getMessage())
                    .log("Ошибка при запросе к StackOverflow API");
            return Optional.empty();
        }
    }

    @Override
    public Optional<List<StackOverflowAnswerResponse>> fetchAnswers(Long id) {
        String url = UriComponentsBuilder.fromUriString("https://api.stackexchange.com/2.3")
            .path("/questions/{id}/answers")
            .queryParam("site", "stackoverflow")
            .buildAndExpand(id)
            .toUriString();

        try {
            StackOverflowAnswerWrapper response = restClient
                .get()
                .uri(url)
                .retrieve()
                .body(StackOverflowAnswerWrapper.class);

            return Optional.ofNullable(response).map(StackOverflowAnswerWrapper::getItems);

        } catch (Exception e) {
            log.atError()
                .addKeyValue("questionId", id)
                .addKeyValue("error", e.getMessage())
                .log("Ошибка при получении ответов");
            return Optional.empty();
        }
    }

    @Override
    public Optional<List<StackOverflowCommentResponse>> fetchComments(Long id) {
        String url = UriComponentsBuilder.fromUriString("https://api.stackexchange.com/2.3")
            .path("/questions/{id}/comments")
            .queryParam("site", "stackoverflow")
            .buildAndExpand(id)
            .toUriString();

        try {
            StackOverflowCommentWrapper response = restClient
                .get()
                .uri(url)
                .retrieve()
                .body(StackOverflowCommentWrapper.class);

            return Optional.ofNullable(response).map(StackOverflowCommentWrapper::getItems);

        } catch (Exception e) {
            log.atError()
                .addKeyValue("questionId", id)
                .addKeyValue("error", e.getMessage())
                .log("Ошибка при получении комментариев");
            return Optional.empty();
        }
    }
}
