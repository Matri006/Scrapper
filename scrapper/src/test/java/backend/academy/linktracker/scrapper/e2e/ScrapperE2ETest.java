package backend.academy.linktracker.scrapper.e2e;

import backend.academy.dto.responses.ListLink;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.io.File;
import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@Testcontainers
public class ScrapperE2ETest {

    @Container
    private static final ComposeContainer COMPOSE =
        new ComposeContainer(new File("docker-compose.test.yml"))
            .withOptions("--compatibility")  // Только это
            .withExposedService("scrapper", 8081,
                Wait.forHttp("/actuator/health")
                    .forStatusCode(200)
                    .withStartupTimeout(Duration.ofSeconds(60)))
            .withExposedService("bot", 8080,
                Wait.forHttp("/actuator/health")
                    .forStatusCode(200)
                    .withStartupTimeout(Duration.ofSeconds(60)));

    private static RestClient scrapperClient;
    private static RestClient botClient;

    @BeforeAll
    static void setUp() {
        Integer scrapperPort = COMPOSE.getServicePort("scrapper", 8081);
        Integer botPort = COMPOSE.getServicePort("bot", 8080);
        scrapperClient = RestClient.builder()
            .baseUrl("http://localhost:" + scrapperPort)
            .build();

        botClient = RestClient.builder()
            .baseUrl("http://localhost:" + botPort)
            .build();
    }

    @Test
    void testFullWorkflow() {
        Long chatId = 12345L;
        scrapperClient.post()
            .uri("/tg-chat/{chatId}", chatId)
            .retrieve()
            .toBodilessEntity();
        String trackResponse = botClient.post()
            .uri("/api/bot")
            .body(new BotMessage(chatId, "/track"))
            .retrieve()
            .body(String.class);

        assertThat(trackResponse).contains("Отправьте ссылку");
        String linkResponse = botClient.post()
            .uri("/api/bot")
            .body(new BotMessage(chatId, "https://github.com/spring-projects/spring-boot"))
            .retrieve()
            .body(String.class);

        assertThat(linkResponse).contains("теги");
        String tagsResponse = botClient.post()
            .uri("/api/bot")
            .body(new BotMessage(chatId, "test, e2e"))
            .retrieve()
            .body(String.class);

        assertThat(tagsResponse).contains("успешно добавлена");
        String listResponse = botClient.post()
            .uri("/api/bot")
            .body(new BotMessage(chatId, "/list"))
            .retrieve()
            .body(String.class);

        assertThat(listResponse).contains("spring-boot");
        assertThat(listResponse).contains("test");
        List<?> scrapperLinks = scrapperClient.get()
            .uri("/links")
            .header("Tg-Chat-Id", chatId.toString())
            .retrieve()
            .body(List.class);

        assertThat(scrapperLinks).isNotNull();
        assertThat(scrapperLinks.isEmpty()).isFalse();
    }
    record BotMessage(Long chatId, String text) {}
}
