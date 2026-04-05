package backend.academy.linktracker.bot.services;

import static org.mockito.Mockito.*;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.bot.clients.ScrapperClient;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ScrapperServiceTest {

    @Mock
    private ScrapperClient scrapperClient;

    @Captor
    private ArgumentCaptor<AddLink> addLinkCaptor;

    @Captor
    private ArgumentCaptor<RemoveLink> removeLinkCaptor;

    private ScrapperService scrapperService;
    private final Long CHAT_ID = 12345L;

    @BeforeEach
    void setUp() {
        scrapperService = new ScrapperService(scrapperClient);
    }

    @Test
    void shouldCallClientTest() {
        scrapperService.registerChat(CHAT_ID);
        verify(scrapperClient).registerChat(CHAT_ID);
    }

    @Test
    void removeChatTest() {
        scrapperService.removeChat(CHAT_ID);
        verify(scrapperClient).removeChat(CHAT_ID);
    }

    @Test
    void getLinksWithTagTest() {
        String tag = "test-tag";
        ListLink expectedResponse = new ListLink();

        when(scrapperClient.getLinks(CHAT_ID, tag, 10, 0)).thenReturn(expectedResponse);

        ListLink result = scrapperService.getLinks(CHAT_ID, tag);

        verify(scrapperClient).getLinks(CHAT_ID, tag, 10, 0);
        assert result == expectedResponse;
    }

    @Test
    void getLinksWithoutTagTest() {
        ListLink expectedResponse = new ListLink();

        when(scrapperClient.getLinks(CHAT_ID, null, 10, 0)).thenReturn(expectedResponse);

        ListLink result = scrapperService.getLinks(CHAT_ID, null);

        verify(scrapperClient).getLinks(CHAT_ID, null, 10, 0);
        assert result == expectedResponse;
    }

    @Test
    void addLinkTest() {
        String url = "https://github.com/test";
        List<String> tags = List.of("tag1", "tag2");
        AddLink expectedRequest = new AddLink(url, tags);

        when(scrapperClient.addLink(eq(CHAT_ID), any(AddLink.class))).thenReturn(expectedRequest);

        AddLink result = scrapperService.addLink(CHAT_ID, url, tags);

        verify(scrapperClient).addLink(eq(CHAT_ID), addLinkCaptor.capture());
        AddLink captured = addLinkCaptor.getValue();

        assert captured.getLink().equals(url);
        assert captured.getTags().equals(tags);
        assert result == expectedRequest;
    }

    @Test
    void addLinkWithEmptyTagsTest() {
        String url = "https://github.com/test";
        List<String> tags = List.of();

        scrapperService.addLink(CHAT_ID, url, tags);

        verify(scrapperClient).addLink(eq(CHAT_ID), addLinkCaptor.capture());
        AddLink captured = addLinkCaptor.getValue();

        assert captured.getLink().equals(url);
        assert captured.getTags().isEmpty();
    }

    @Test
    void removeLinkTest() {
        String url = "https://github.com/test";

        scrapperService.removeLink(CHAT_ID, url);

        verify(scrapperClient).removeLink(eq(CHAT_ID), removeLinkCaptor.capture());
        RemoveLink captured = removeLinkCaptor.getValue();

        assert captured.getLink().equals(url);
    }
}
