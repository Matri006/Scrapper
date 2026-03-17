package backend.academy.linktracker.bot.handlers;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.services.ScrapperService;
import backend.academy.linktracker.bot.services.TelegramSender;
import backend.academy.linktracker.bot.services.handlers.StartHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class StartHandlerTest {
    @Mock
    private TelegramSender sender;

    @Mock
    private ScrapperService scrapperService;

    @Captor
    private ArgumentCaptor<String> messageCaptor;

    @Captor
    private ArgumentCaptor<Long> chatIdCaptor;

    private StartHandler startHandler;

    @BeforeEach
    void setUp() {
        startHandler = new StartHandler(sender, scrapperService);
    }

    @Test
    void startCommandTest() {
        assertThat(startHandler.getCommand()).isEqualTo(Commands.START);
    }

    @Test
    void startMessageTest() {
        // Arrange
        Long chatId = 12345L;

        // Act
        startHandler.handle(chatId, "");

        // Assert
        verify(sender).sendMsg(chatIdCaptor.capture(), messageCaptor.capture());
        assertThat(chatIdCaptor.getValue()).isEqualTo(chatId);
        assertThat(messageCaptor.getValue()).isEqualTo(Responses.START_RESPONSE.getAnswer());
        verify(scrapperService).registerChat(chatId);
    }
}
