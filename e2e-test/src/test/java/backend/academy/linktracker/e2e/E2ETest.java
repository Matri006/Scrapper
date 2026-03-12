package backend.academy.linktracker.e2e;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.requests.UpdateLink;
import backend.academy.dto.responses.LinkResponse;
import backend.academy.dto.responses.ListLink;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class E2ETest {

    private static final Network network = Network.newNetwork();
    private static final ObjectMapper objectMapper = new ObjectMapper()
        .registerModule(new JavaTimeModule());
    private static final HttpClient httpClient = HttpClient.newHttpClient();

    @Container
    private static final GenericContainer<?> scrapperContainer = new GenericContainer<>("scrapper:latest")
        .withExposedPorts(8080)
        .withNetwork(network)
        .withNetworkAliases("scrapper")
        .withEnv("SERVER_PORT", "8080")
        .withEnv("APP_BOT_BASE_URL", "http://bot:8081")
        .waitingFor(Wait.forHttp("/").forPort(8080).forStatusCode(404));

    @Container
    private static final GenericContainer<?> botContainer = new GenericContainer<>("bot:latest")
        .withExposedPorts(8081)
        .withNetwork(network)
        .withNetworkAliases("bot")
        .dependsOn(scrapperContainer)
        .withEnv("SERVER_PORT", "8081")
        .withEnv("APP_SCRAPPER_BASE_URL", "http://scrapper:8080")
        .waitingFor(Wait.forHttp("/").forPort(8081).forStatusCode(404));

    private String scrapperBaseUrl;
    private String botBaseUrl;

    @BeforeAll
    void setUpAll() {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @BeforeEach
    void setUp() {
        scrapperBaseUrl = "http://localhost:" + scrapperContainer.getMappedPort(8080);
        botBaseUrl = "http://localhost:" + botContainer.getMappedPort(8081);
        System.out.println("Scrapper URL: " + scrapperBaseUrl);
        System.out.println("Bot URL: " + botBaseUrl);
    }

    @Test
    void testRegisterChat() throws Exception {
        Long chatId = 1L;

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/tg-chat/" + chatId))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Register chat response status: " + response.statusCode());
        System.out.println("Register chat response body: " + response.body());

        assertEquals(200, response.statusCode());
    }

    @Test
    void testAddAndGetLink() throws Exception {
        Long chatId = 100L;
        HttpRequest registerRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/tg-chat/" + chatId))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build();
        httpClient.send(registerRequest, HttpResponse.BodyHandlers.ofString());
        AddLink addLink = new AddLink("https://github.com/user/repo", List.of("test", "java"));
        String addJson = objectMapper.writeValueAsString(addLink);
        HttpRequest addRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/links"))
            .header("Content-Type", "application/json")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .POST(HttpRequest.BodyPublishers.ofString(addJson))
            .build();
        HttpResponse<String> addResponse = httpClient.send(addRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("Add link response status: " + addResponse.statusCode());
        System.out.println("Add link response body: " + addResponse.body());
        assertEquals(200, addResponse.statusCode());
        HttpRequest getRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/links"))
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .GET()
            .build();
        HttpResponse<String> getResponse = httpClient.send(getRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("Get links response status: " + getResponse.statusCode());
        System.out.println("Get links response body: " + getResponse.body());
        assertEquals(200, getResponse.statusCode());
        ListLink links = objectMapper.readValue(getResponse.body(), ListLink.class);
        assertNotNull(links);
        assertEquals(1, links.getResponse().size());
        assertEquals("https://github.com/user/repo", links.getResponse().get(0).getUrl());
        assertTrue(links.getResponse().get(0).getTags().contains("java"));
    }

    @Test
    void testAddAndRemoveLink() throws Exception {
        Long chatId = 200L;


        HttpRequest registerRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/tg-chat/" + chatId))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build();
        httpClient.send(registerRequest, HttpResponse.BodyHandlers.ofString());


        AddLink addLink = new AddLink("https://github.com/user/repo", List.of("test"));
        String addJson = objectMapper.writeValueAsString(addLink);

        HttpRequest addRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/links"))
            .header("Content-Type", "application/json")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .POST(HttpRequest.BodyPublishers.ofString(addJson))
            .build();
        HttpResponse<String> addResponse = httpClient.send(addRequest, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, addResponse.statusCode());


        RemoveLink removeLink = new RemoveLink("https://github.com/user/repo");
        String removeJson = objectMapper.writeValueAsString(removeLink);

        HttpRequest removeRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/links"))
            .header("Content-Type", "application/json")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .method("DELETE", HttpRequest.BodyPublishers.ofString(removeJson))
            .build();

        HttpResponse<String> removeResponse = httpClient.send(removeRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("Remove link response status: " + removeResponse.statusCode());
        System.out.println("Remove link response body: " + removeResponse.body());
        assertEquals(200, removeResponse.statusCode());


        HttpRequest getRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/links"))
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .GET()
            .build();

        HttpResponse<String> getResponse = httpClient.send(getRequest, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, getResponse.statusCode());

        ListLink links = objectMapper.readValue(getResponse.body(), ListLink.class);
        assertTrue(links.getResponse().isEmpty());
    }

    @Test
    void testDuplicateLinkSubscription() throws Exception {
        Long chatId = 300L;


        HttpRequest registerRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/tg-chat/" + chatId))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build();
        httpClient.send(registerRequest, HttpResponse.BodyHandlers.ofString());


        AddLink addLink = new AddLink("https://github.com/user/repo", List.of("test"));
        String addJson = objectMapper.writeValueAsString(addLink);

        HttpRequest addRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/links"))
            .header("Content-Type", "application/json")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .POST(HttpRequest.BodyPublishers.ofString(addJson))
            .build();

        HttpResponse<String> firstAdd = httpClient.send(addRequest, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, firstAdd.statusCode());


        HttpResponse<String> secondAdd = httpClient.send(addRequest, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, secondAdd.statusCode());
    }

    @Test
    void testGetLinksWithTagFilter() throws Exception {
        Long chatId = 400L;


        HttpRequest registerRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/tg-chat/" + chatId))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build();
        httpClient.send(registerRequest, HttpResponse.BodyHandlers.ofString());


        AddLink link1 = new AddLink("https://github.com/user/repo1", List.of("java", "backend"));
        AddLink link2 = new AddLink("https://github.com/user/repo2", List.of("python", "backend"));

        String addJson1 = objectMapper.writeValueAsString(link1);
        String addJson2 = objectMapper.writeValueAsString(link2);

        HttpRequest addRequest1 = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/links"))
            .header("Content-Type", "application/json")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .POST(HttpRequest.BodyPublishers.ofString(addJson1))
            .build();

        HttpRequest addRequest2 = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/links"))
            .header("Content-Type", "application/json")
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .POST(HttpRequest.BodyPublishers.ofString(addJson2))
            .build();

        httpClient.send(addRequest1, HttpResponse.BodyHandlers.ofString());
        httpClient.send(addRequest2, HttpResponse.BodyHandlers.ofString());

        HttpRequest getRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/links?tag=java"))
            .header("Tg-Chat-Id", String.valueOf(chatId))
            .GET()
            .build();

        HttpResponse<String> getResponse = httpClient.send(getRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("Get links with tag response status: " + getResponse.statusCode());
        System.out.println("Get links with tag response body: " + getResponse.body());
        assertEquals(200, getResponse.statusCode());

        ListLink links = objectMapper.readValue(getResponse.body(), ListLink.class);
        assertEquals(1, links.getResponse().size());
        assertTrue(links.getResponse().get(0).getTags().contains("java"));
    }

    @Test
    void testAddLinkToNonExistentChat() throws Exception {
        Long nonExistentChatId = 999L;

        AddLink addLink = new AddLink("https://github.com/user/repo", List.of("test"));
        String addJson = objectMapper.writeValueAsString(addLink);

        HttpRequest addRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/links"))
            .header("Content-Type", "application/json")
            .header("Tg-Chat-Id", String.valueOf(nonExistentChatId))
            .POST(HttpRequest.BodyPublishers.ofString(addJson))
            .build();

        HttpResponse<String> addResponse = httpClient.send(addRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("Add to non-existent chat response status: " + addResponse.statusCode());
        System.out.println("Add to non-existent chat response body: " + addResponse.body());
        assertEquals(200, addResponse.statusCode());
    }

    @Test
    void testDeleteNonExistentChat() throws Exception {
        Long nonExistentChatId = 999L;

        HttpRequest deleteRequest = HttpRequest.newBuilder()
            .uri(URI.create(scrapperBaseUrl + "/tg-chat/" + nonExistentChatId))
            .DELETE()
            .build();

        HttpResponse<String> deleteResponse = httpClient.send(deleteRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("Delete non-existent chat response status: " + deleteResponse.statusCode());
        System.out.println("Delete non-existent chat response body: " + deleteResponse.body());
        assertEquals(200, deleteResponse.statusCode());
    }
}
