package backend.academy.linktracker.scrapper.clients.impl;

import backend.academy.linktracker.scrapper.clients.GitHabClient;
import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class MyGitHubClient implements GitHabClient {
    private final RestClient restClient;
    private final GithubProperties githubProperties;

    public MyGitHubClient(@Qualifier("gitHubRestClient") RestClient restClient, GithubProperties properties) {
        this.restClient = restClient;
        this.githubProperties = properties;
    }

    @Override
    public Optional<GitHubResponse> fetchRepository(String owner, String repo) {
        String url = String.format("https://api.github.com/repos/%s/%s", owner, repo);
        log.atDebug()
                .addKeyValue("url", url)
                .addKeyValue("owner", owner)
                .addKeyValue("repo", repo)
                .log("Запрос к GitHub API");
        try {
            GitHubResponse response = restClient
                    .get()
                    .uri(url)
                    .header("Authorization", "Bearer " + githubProperties.getToken())
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        log.atWarn()
                                .addKeyValue("status", res.getStatusCode())
                                .addKeyValue("url", url)
                                .log("Репозиторий не найден");
                    })
                    .body(GitHubResponse.class);
            return Optional.ofNullable(response);
        } catch (Exception e) {
            log.atError()
                    .addKeyValue("url", url)
                    .addKeyValue("error", e.getMessage())
                    .log("Ошибка при запросе к GitHub API");
            return Optional.empty();
        }
    }
}
