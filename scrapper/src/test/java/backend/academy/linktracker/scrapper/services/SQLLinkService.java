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
@TestPropertySource(properties = "app.access-type=SQL")
public class SQLLinkService extends TestcontainersConfiguration {
    @Autowired
    private ChatService chatService;

    @Autowired
    private LinkService linkService;

    @Test
    void addLink_sqlImplementation_shouldSaveLink() {

        Long chatId = 10L;
        chatService.register(chatId);

        AddLink request = new AddLink(
            "https://stackoverflow.com/questions/123456",
            List.of("java")
        );

        linkService.addLink(chatId, request);

        ListLink result = linkService.getLinks(chatId, null);

        Assertions.assertEquals(1, result.getResponse().size());
    }

    @Test
    void removeLink_sqlImplementation_shouldDeleteLink() {

        Long chatId = 11L;
        chatService.register(chatId);

        AddLink request = new AddLink(
            "https://stackoverflow.com/questions/999",
            List.of("sql")
        );

        linkService.addLink(chatId, request);

        RemoveLink removeRequest = new RemoveLink(
            "https://stackoverflow.com/questions/999"
        );

        linkService.removeLink(chatId, removeRequest);

        ListLink result = linkService.getLinks(chatId, null);

        Assertions.assertEquals(0, result.getResponse().size());
    }
}
