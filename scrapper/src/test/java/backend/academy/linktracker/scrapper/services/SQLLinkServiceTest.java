package backend.academy.linktracker.scrapper.services;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.services.interfaces.ChatService;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = "app.access-type=SQL")
class SQLLinkServiceTest extends TestcontainersConfiguration {

    @Autowired
    private ChatService chatService;

    @Autowired
    private LinkService linkService;

    @Test
    void addLink_shouldSaveLink() {
        //Arrange
        Long chatId = 10L;
        chatService.register(chatId);
        AddLink request = new AddLink(
            "https://stackoverflow.com/questions/123456",
            List.of("java")
        );

        //Act
        linkService.addLink(chatId, request);
        ListLink result = linkService.getLinks(chatId, null);

        //Assert
        assertEquals(1, result.getResponse().size());
    }

    @Test
    void removeLink_shouldDeleteLink() {
        //Arrange
        Long chatId = 11L;
        chatService.register(chatId);
        AddLink request = new AddLink(
            "https://stackoverflow.com/questions/999",
            List.of("sql")
        );

        //Act
        linkService.addLink(chatId, request);
        linkService.removeLink(chatId, new RemoveLink(request.getLink()));
        ListLink result = linkService.getLinks(chatId, null);

        //Assert
        assertTrue(result.getResponse().isEmpty());
    }
}
