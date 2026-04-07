package backend.academy.linktracker.scrapper.clients.impl;

import backend.academy.linktracker.scrapper.clients.GitHabClient;
import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import backend.academy.linktracker.scrapper.dto.responses.GitHubIssueResponse;
import backend.academy.linktracker.scrapper.dto.responses.GitHubPullRequestResponse;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
@Slf4j
public class MyGitHubClient implements GitHabClient {

    private final RestClient restClient;
    private final GithubProperties githubProperties;

    public MyGitHubClient(@Qualifier("gitHubRestClient") RestClient restClient, GithubProperties properties) {
        this.restClient = restClient;
        this.githubProperties = properties;
    }

    private String authToken() {
        return "Bearer " + githubProperties.getToken();
    }

    @Override
    public Optional<GitHubResponse> fetchRepository(String owner, String repo) {
        String url = String.format("/repos/%s/%s", owner, repo);

        try {
            GitHubResponse response = restClient
                    .get()
                    .uri(url)
                    .header("Authorization", authToken())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        log.error("GitHub error: status={} url={}", res.getStatusCode(), url);
                    })
                    .body(GitHubResponse.class);

            return Optional.ofNullable(response);

        } catch (RestClientResponseException e) {
            log.error(
                    "GitHub HTTP error. status={} body={} url={}",
                    e.getStatusCode(),
                    e.getResponseBodyAsString(),
                    url,
                    e);

        } catch (Exception e) {
            log.error("Unexpected error while fetching repo. url={}", url, e);
        }

        return Optional.empty();
    }

    @Override
    public Optional<List<GitHubIssueResponse>> fetchIssues(String owner, String repo) {
        String url = String.format("https://api.github.com/repos/%s/%s/issues", owner, repo);

        try {
            GitHubIssueResponse[] response = restClient
                    .get()
                    .uri(url)
                    .header("Authorization", authToken())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        log.error("GitHub error (issues): status={} url={}", res.getStatusCode(), url);
                    })
                    .body(GitHubIssueResponse[].class);

            return Optional.ofNullable(response).map(Arrays::asList);

        } catch (RestClientResponseException e) {
            log.error(
                    "GitHub HTTP error (issues). status={} body={} url={}",
                    e.getStatusCode(),
                    e.getResponseBodyAsString(),
                    url,
                    e);

        } catch (Exception e) {
            log.error("Unexpected error while fetching issues. url={}", url, e);
        }

        return Optional.empty();
    }

    @Override
    public Optional<List<GitHubPullRequestResponse>> fetchPullRequests(String owner, String repo) {
        String url = String.format("https://api.github.com/repos/%s/%s/pulls", owner, repo);

        try {
            GitHubPullRequestResponse[] response = restClient
                    .get()
                    .uri(url)
                    .header("Authorization", authToken())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        log.error("GitHub error (pulls): status={} url={}", res.getStatusCode(), url);
                    })
                    .body(GitHubPullRequestResponse[].class);

            return Optional.ofNullable(response).map(Arrays::asList);

        } catch (RestClientResponseException e) {
            log.error(
                    "GitHub HTTP error (pulls). status={} body={} url={}",
                    e.getStatusCode(),
                    e.getResponseBodyAsString(),
                    url,
                    e);

        } catch (Exception e) {
            log.error("Unexpected error while fetching pull requests. url={}", url, e);
        }

        return Optional.empty();
    }
}
