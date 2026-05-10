package backend.academy.linktracker.scrapper.resilient;

import backend.academy.dto.requests.LinkUpdate;
import backend.academy.linktracker.scrapper.clients.ResilientBotClient;
import backend.academy.linktracker.scrapper.clients.impl.MyBotClient;
import backend.academy.linktracker.scrapper.services.senders.OutboxWriter;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ResilientBotClientTest {
    @Mock
    private MyBotClient httpClient;

    @Mock
    private OutboxWriter kafka;

    private CircuitBreaker circuitBreaker;
    private ResilientBotClient client;

    @BeforeEach
    void setUp() {
        circuitBreaker = CircuitBreaker.ofDefaults("bot");

        client = new ResilientBotClient(httpClient, kafka, circuitBreaker);
    }

    @Test
    void shouldSendViaKafkaWhenHttpFails() {
        doThrow(new RuntimeException("fail"))
            .when(httpClient).sendUpdate(any());

        client.sendUpdate(new LinkUpdate());

        verify(kafka, times(1)).send(any());
    }

    @Test
    void shouldNotCallKafkaWhenHttpSuccess() {
        doNothing().when(httpClient).sendUpdate(any());

        client.sendUpdate(new LinkUpdate());

        verify(kafka, never()).send(any());
    }

    @Test
    void shouldNotCrashWhenNoFallback() {
        ResilientBotClient noFallback =
            new ResilientBotClient(httpClient, null, circuitBreaker);

        doThrow(new RuntimeException("fail"))
            .when(httpClient).sendUpdate(any());

        noFallback.sendUpdate(new LinkUpdate());
    }
}
