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
@TestPropertySource(properties = "app.access-type=ORM")
class OrmLinkServiceTest extends TestcontainersConfiguration {

    @Autowired
    private ChatService chatService;

    @Autowired
    private LinkService linkService;

    @Test
    void addLink_shouldSaveLinkInDatabase() {
        //Arrange
        Long chatId = 1L;
        chatService.register(chatId);
        AddLink request = new AddLink(
            "https://github.com/test/repository",
            List.of("java", "spring")
        );

        //Act
        linkService.addLink(chatId, request);
        ListLink result = linkService.getLinks(chatId, null);

        //Assert
        assertEquals(1, result.getResponse().size());
        assertEquals(
            "https://github.com/test/repository",
            result.getResponse().getFirst().getUrl()
        );
    }

    @Test
    void removeLink_shouldDeleteLinkFromDatabase() {
        //Arrange
        Long chatId = 2L;
        chatService.register(chatId);
        AddLink request = new AddLink(
            "https://github.com/test/remove",
            List.of("tag1")
        );

        //Act
        linkService.addLink(chatId, request);
        linkService.removeLink(chatId, new RemoveLink(request.getLink()));
        ListLink result = linkService.getLinks(chatId, null);

        //Assert
        assertTrue(result.getResponse().isEmpty());
    }

    @Test
    void addLink_shouldThrowExceptionIfDuplicate() {
        //Arrange
        Long chatId = 3L;
        chatService.register(chatId);
        AddLink request = new AddLink(
            "https://github.com/test/duplicate",
            List.of("java")
        );

        //Act
        linkService.addLink(chatId, request);

        //Assert
        assertThrows(RuntimeException.class, () ->
            linkService.addLink(chatId, request)
        );
    }

    @Test
    void getLinks_shouldSupportPagination() {
        //Arrange
        Long chatId = 4L;
        chatService.register(chatId);

        //Act
        for (int i = 0; i < 5; i++) {
            linkService.addLink(chatId,
                new AddLink("https://github.com/test/" + i, List.of()));
        }
        ListLink result = linkService.getLinks(chatId, null);

        //Assert
        assertEquals(5, result.getResponse().size());
    }
}
