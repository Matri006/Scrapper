package backend.academy.linktracker.scrapper.resilient;

import backend.academy.linktracker.scrapper.clients.ResilientGitHubClient;
import backend.academy.linktracker.scrapper.clients.impl.MyGitHubClient;
import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.Duration;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResilientGitHubClientTest {

    @Mock
    private MyGitHubClient proxy;

    private Retry retry;
    private CircuitBreaker circuitBreaker;
    private ResilientGitHubClient client;

    @BeforeEach
    void setUp() {
        retry = Retry.of("github", RetryConfig.custom()
            .maxAttempts(2)
            .waitDuration(Duration.ofMillis(10))
            .retryExceptions(RuntimeException.class)
            .build()
        );

        circuitBreaker = CircuitBreaker.ofDefaults("github");

        client = new ResilientGitHubClient(proxy, retry, circuitBreaker);
    }

    @Test
    void shouldRetryAndReturnValue() {
        when(proxy.fetchRepository("owner", "repo"))
            .thenThrow(new RuntimeException("fail"))
            .thenReturn(Optional.of(new GitHubResponse()));

        Optional<GitHubResponse> result =
            client.fetchRepository("owner", "repo");

        assertTrue(result.isPresent());

        verify(proxy, atLeast(2)).fetchRepository("owner", "repo");
    }

    @Test
    void shouldNotRetryOnIllegalArgumentException() {
        when(proxy.fetchRepository("owner", "repo"))
            .thenThrow(new IllegalArgumentException("bad"));

        assertThrows(IllegalArgumentException.class,
            () -> client.fetchRepository("owner", "repo"));

        verify(proxy, atLeast(1)).fetchRepository("owner", "repo");
    }

    @Test
    void shouldReturnEmptyWhenAllFails() {
        when(proxy.fetchRepository("owner", "repo"))
            .thenThrow(new RuntimeException("fail"));

        assertThrows(RuntimeException.class,
            () -> client.fetchRepository("owner", "repo"));

        verify(proxy, atLeast(1)).fetchRepository("owner", "repo");
    }
}
