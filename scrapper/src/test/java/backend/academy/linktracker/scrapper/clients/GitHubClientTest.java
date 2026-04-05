package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.clients.impl.MyGitHubClient;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.util.Optional;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

@WireMockTest(httpPort = 8089)
class GitHubClientTest {

    @Test
    void shouldReturnRepositoryWhenApiReturnsOk() {
        // Arrange
        stubFor(get(urlEqualTo("/repos/test/repo"))
            .willReturn(okJson("""
                {
                  "name": "repo",
                  "full_name": "test/repo"
                }
            """)));
        RestClient restClient = RestClient.builder()
            .baseUrl("http://localhost:8089")
            .build();
        GithubProperties properties = new GithubProperties();
        MyGitHubClient client = new MyGitHubClient(restClient, properties);

        // Act
        Optional<?> result = client.fetchRepository("test", "repo");

        // Assert
        assertTrue(result.isPresent());
    }

    @Test
    void shouldReturnEmptyWhenApiReturnsError() {
        // Arrange
        stubFor(get(urlEqualTo("/repos/test/repo"))
            .willReturn(serverError()));

        RestClient restClient = RestClient.builder()
            .baseUrl("http://localhost:8089")
            .build();

        GithubProperties properties = new GithubProperties();
        MyGitHubClient client = new MyGitHubClient(restClient, properties);

        // Act
        Optional<?> result = client.fetchRepository("test", "repo");

        // Assert
        assertTrue(result.isEmpty());
    }
}
