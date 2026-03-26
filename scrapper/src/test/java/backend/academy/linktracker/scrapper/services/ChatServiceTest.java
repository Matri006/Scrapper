package backend.academy.linktracker.scrapper.services;

import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.services.interfaces.ChatService;
import backend.academy.linktracker.scrapper.services.orm.OrmChatService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatRepository chatRepository;

    @InjectMocks
    private OrmChatService chatService;

    private final Long CHAT_ID = 12345L;

    @Test
    void register_WhenChatNotExists_ShouldSaveChat() {
        when(chatRepository.exists(CHAT_ID)).thenReturn(false);

        chatService.register(CHAT_ID);

        verify(chatRepository).save(any(Chat.class));
    }

    @Test
    void register_WhenChatExists_ShouldNotSaveChat() {
        when(chatRepository.exists(CHAT_ID)).thenReturn(true);

        chatService.register(CHAT_ID);

        verify(chatRepository, never()).save(any(Chat.class));
    }

    @Test
    void remove_WhenChatExists_ShouldRemoveChat() {
        when(chatRepository.exists(CHAT_ID)).thenReturn(true);

        chatService.remove(CHAT_ID);

        verify(chatRepository).removeChat(CHAT_ID);
    }

    @Test
    void remove_WhenChatNotExists_ShouldNotRemoveChat() {
        when(chatRepository.exists(CHAT_ID)).thenReturn(false);

        chatService.remove(CHAT_ID);

        verify(chatRepository, never()).removeChat(CHAT_ID);
    }
}
