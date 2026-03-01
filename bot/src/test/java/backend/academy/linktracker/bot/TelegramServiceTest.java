package backend.academy.linktracker.bot;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.services.ScrapperService;
import backend.academy.linktracker.bot.services.TelegramService;
import com.pengrad.telegrambot.ExceptionHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.BaseResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class TelegramServiceTest {
    @Mock
    private TelegramBot telegramBot;

    @Mock
    private BaseResponse baseResponse;

    @Captor
    private ArgumentCaptor<SendMessage> sendMessageCaptor;

    private TelegramService telegramService;

    @Mock
    private ScrapperService scrapperService;

    @BeforeEach
    void setup() {
        telegramService = new TelegramService(telegramBot, scrapperService);
    }

    @Test
    void initBotTest() {
        // Arrange
        when(telegramBot.execute(any(SetMyCommands.class))).thenReturn(baseResponse);
        when(baseResponse.isOk()).thenReturn(true);

        // Act
        telegramService.init();

        // Assert
        verify(telegramBot).execute(any(SetMyCommands.class));
        verify(telegramBot).setUpdatesListener(any(UpdatesListener.class), (ExceptionHandler) any());
    }

    @Test
    void handleStartCommandTest() {
        // Arrange
        Long chatId = 12345L;
        when(telegramBot.execute(any(SendMessage.class))).thenReturn(null);

        // Act
        telegramService.handleCommand(chatId, Commands.START);

        // Assert
        verify(telegramBot).execute(sendMessageCaptor.capture());
        SendMessage capturedMessage = sendMessageCaptor.getValue();
        assertThat(capturedMessage.getParameters().get("chat_id")).isEqualTo(chatId);
        assertThat(capturedMessage.getParameters().get("text")).isEqualTo(Responses.START_RESPONSE.getAnswer());
    }

    @Test
    void handleHelpCommandTest() {
        // Arrange
        Long chatId = 12345L;
        when(telegramBot.execute(any(SendMessage.class))).thenReturn(null);

        // Act
        telegramService.handleCommand(chatId, Commands.HELP);

        // Assert
        verify(telegramBot).execute(sendMessageCaptor.capture());
        SendMessage capturedMessage = sendMessageCaptor.getValue();
        assertThat(capturedMessage.getParameters().get("text")).isEqualTo(Responses.HELP_RESPONSE.getAnswer());
    }

    @Test
    void hanleDefaultCommand() {
        // Arrange
        Long chatId = 12345L;
        when(telegramBot.execute(any(SendMessage.class))).thenReturn(null);

        // Act
        telegramService.sendMsg(chatId, telegramService.getDefaultResponse());

        // Assert
        verify(telegramBot).execute(sendMessageCaptor.capture());
        SendMessage capturedMessage = sendMessageCaptor.getValue();
        assertThat(capturedMessage.getParameters().get("text"))
                .isEqualTo("Такой команды не существует!\nПожалуйста, повторите запрос");
    }

    @Test
    void validCommandTest() {
        // Arrange
        Long chatId = 12345L;
        when(telegramBot.execute(any(SendMessage.class))).thenReturn(null);

        // Act
        telegramService.handleMessage(chatId, Commands.START);

        // Assert
        verify(telegramBot).execute(any(SendMessage.class));
    }

    @Test
    void nullCommandTest() {
        // Arrange
        Long chatId = 12345L;
        String message = "skjdfhnks";
        when(telegramBot.execute(any(SendMessage.class))).thenThrow(new RuntimeException("Test exception"));

        // Act
        telegramService.sendMsg(chatId, message);

        // Assert
        verify(telegramBot).execute(any(SendMessage.class));
    }
}
