package backend.academy.linktracker.bot.handlers;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.services.TelegramSender;
import backend.academy.linktracker.bot.services.handlers.HelpHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class HelpHandlerTest {

    @Mock
    private TelegramSender sender;

    @Captor
    private ArgumentCaptor<String> messageCaptor;

    @Captor
    private ArgumentCaptor<Long> chatIdCaptor;

    private HelpHandler helpHandler;

    @BeforeEach
    void setUp() {
        helpHandler = new HelpHandler(sender);
    }

    @Test
    void helpCommandTest() {
        assertThat(helpHandler.getCommand()).isEqualTo(Commands.HELP);
    }

    @Test
    void helpMessageTest() {
        // Arrange
        Long chatId = 12345L;

        // Act
        helpHandler.handle(chatId, "");

        // Assert
        verify(sender).sendMsg(chatIdCaptor.capture(), messageCaptor.capture());
        assertThat(chatIdCaptor.getValue()).isEqualTo(chatId);
        assertThat(messageCaptor.getValue()).isEqualTo(Responses.HELP_RESPONSE.getAnswer());
    }
}
