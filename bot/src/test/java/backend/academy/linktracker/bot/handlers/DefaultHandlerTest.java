package backend.academy.linktracker.bot.handlers;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.services.TelegramSender;
import backend.academy.linktracker.bot.services.handlers.DefaultHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class DefaultHandlerTest {
    @Mock
    private TelegramSender sender;

    @Captor
    private ArgumentCaptor<String> messageCaptor;

    @Captor
    private ArgumentCaptor<Long> chatIdCaptor;

    private DefaultHandler defaultHandler;

    @BeforeEach
    void setUp() {
        defaultHandler = new DefaultHandler(sender);
    }

    @Test
    void getCommandNullTest() {
        assertThat(defaultHandler.getCommand()).isNull();
    }

    @Test
    void sendDefaultMessageTest() {
        // Arrange
        Long chatId = 12345L;
        String expectedMessage = "Такой команды не существует!\nПожалуйста, повторите запрос";

        // Act
        defaultHandler.handle(chatId, "");

        // Assert
        verify(sender).sendMsg(chatIdCaptor.capture(), messageCaptor.capture());
        assertThat(chatIdCaptor.getValue()).isEqualTo(chatId);
        assertThat(messageCaptor.getValue()).isEqualTo(expectedMessage);
    }
}
