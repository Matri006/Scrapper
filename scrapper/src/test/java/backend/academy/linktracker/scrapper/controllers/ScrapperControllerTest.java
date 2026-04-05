package backend.academy.linktracker.scrapper.controllers;

import static org.mockito.Mockito.*;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.linktracker.scrapper.services.interfaces.ChatService;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ScrapperControllerTest {

    @Mock
    private ChatService chatService;

    @Mock
    private LinkService linkService;

    @InjectMocks
    private ScrapperController controller;

    private final Long CHAT_ID = 12345L;

    @Test
    void registerChat_ShouldCallChatService() {
        controller.registerChat(CHAT_ID);
        verify(chatService).register(CHAT_ID);
    }

    @Test
    void removeChat_ShouldCallChatService() {
        controller.removeChat(CHAT_ID);
        verify(chatService).remove(CHAT_ID);
    }

    @Test
    void getLinks_WithoutTag_ShouldCallLinkService() {
        controller.getLinks(CHAT_ID, null, 10, 0);
        verify(linkService).getLinks(CHAT_ID, null, 10, 0);
    }

    @Test
    void getLinks_WithTag_ShouldCallLinkService() {
        String tag = "test";
        controller.getLinks(CHAT_ID, tag, 10, 0);
        verify(linkService).getLinks(CHAT_ID, tag, 10, 0);
    }

    @Test
    void addLink_ShouldCallLinkService() {
        AddLink request = new AddLink("https://github.com/test", null);
        controller.addLink(CHAT_ID, request);
        verify(linkService).addLink(CHAT_ID, request);
    }

    @Test
    void removeLink_ShouldCallLinkService() {
        RemoveLink request = new RemoveLink("https://github.com/test");
        controller.removeLink(CHAT_ID, request);
        verify(linkService).removeLink(CHAT_ID, request);
    }

    @Test
    void handleRuntimeException_ShouldReturnErrorMessage() {
        String errorMessage = "Test error";
        RuntimeException exception = new RuntimeException(errorMessage);

        String result = controller.handleRuntimeException(exception);

        assert result.equals(errorMessage);
    }
}
