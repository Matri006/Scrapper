package backend.academy.linktracker.scrapper.clients;

import backend.academy.dto.requests.LinkUpdate;
import backend.academy.linktracker.scrapper.clients.impl.MyBotClient;
import backend.academy.linktracker.scrapper.services.senders.OutboxWriter;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ResilientBotClient implements BotClient {

    private final MyBotClient httpClient;
    private final Optional<OutboxWriter> kafkaFallback;
    private final CircuitBreaker circuitBreaker;

    @Autowired
    public ResilientBotClient(
        MyBotClient httpClient,
        @Autowired(required = false) OutboxWriter kafkaFallback,
        @Qualifier("botCircuitBreaker") CircuitBreaker circuitBreaker) {
        this.httpClient = httpClient;
        this.kafkaFallback = Optional.ofNullable(kafkaFallback);
        this.circuitBreaker = circuitBreaker;
    }

    @Override
    public void sendUpdate(LinkUpdate update) {
        try {
            circuitBreaker.executeRunnable(() -> httpClient.sendUpdate(update));
            log.debug("Уведомление успешно отправлено через HTTP");
        } catch (Exception e) {
            log.warn("HTTP недоступен ({}), переключаемся на Kafka", e.getMessage());
            kafkaFallback.ifPresentOrElse(
                fallback -> {
                    fallback.send(update);
                    log.info("Уведомление отправлено через Kafka fallback");
                },
                () -> log.error("Нет доступного fallback-механизма для уведомления: {}", update.getId())
            );
        }
    }
}
