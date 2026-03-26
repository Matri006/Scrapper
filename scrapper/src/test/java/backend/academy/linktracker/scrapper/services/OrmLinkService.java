package backend.academy.linktracker.scrapper.services;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.services.interfaces.ChatService;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import java.util.List;

@SpringBootTest
@TestPropertySource(properties = "app.access-type=ORM")
public class OrmLinkService extends TestcontainersConfiguration {
    @Autowired
    private ChatService chatService;

    @Autowired
    private LinkService linkService;

    @Test
    void addLink_shouldSaveLinkInDatabase() {

        Long chatId = 1L;
        chatService.register(chatId);

        AddLink request = new AddLink(
            "https://github.com/test/repository",
            List.of("java", "spring")
        );

        linkService.addLink(chatId, request);

        ListLink result = linkService.getLinks(chatId, null);

        Assertions.assertEquals(1, result.getResponse().size());
        Assertions.assertEquals("https://github.com/test/repository", result.getResponse().getFirst().getUrl());
    }

    @Test
    void removeLink_shouldDeleteLinkFromDatabase() {

        Long chatId = 2L;
        chatService.register(chatId);

        AddLink request = new AddLink(
            "https://github.com/test/remove",
            List.of("tag1")
        );

        linkService.addLink(chatId, request);

        RemoveLink removeRequest = new RemoveLink(
            "https://github.com/test/remove"
        );

        linkService.removeLink(chatId, removeRequest);

        ListLink result = linkService.getLinks(chatId, null);

        Assertions.assertEquals(0, result.links().size());
    }

    @Test
    void addLink_shouldThrowExceptionIfDuplicate() {

        Long chatId = 3L;
        chatService.register(chatId);

        AddLink request = new AddLink(
            "https://github.com/test/duplicate",
            List.of("java")
        );

        linkService.addLink(chatId, request);

        Assertions.assertThrows(RuntimeException.class, () -> {
            linkService.addLink(chatId, request);
        });
    }
}
