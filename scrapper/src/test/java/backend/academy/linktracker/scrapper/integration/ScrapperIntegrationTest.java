package backend.academy.linktracker.scrapper.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.http.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class ScrapperIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:15")
        .withDatabaseName("testdb")
        .withUsername("test")
        .withPassword("test");

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void addAndGetLinkTest() {
        Long chatId = 12345L;
        restTemplate.postForEntity("/tg-chat/{chatId}", null, Void.class, chatId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Tg-Chat-Id", chatId.toString());

        String addLinkRequest = """
            {
                "link": "https://github.com/spring-projects/spring-boot",
                "tags": ["test", "integration"]
            }
            """;

        HttpEntity<String> request = new HttpEntity<>(addLinkRequest, headers);
        ResponseEntity<String> addResponse = restTemplate.exchange(
            "/links",
            HttpMethod.POST,
            request,
            String.class
        );
        assertThat(addResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        ResponseEntity<String> getResponse = restTemplate.exchange(
            "/links",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            String.class
        );
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).contains("spring-boot");
        assertThat(getResponse.getBody()).contains("test");
    }
}
