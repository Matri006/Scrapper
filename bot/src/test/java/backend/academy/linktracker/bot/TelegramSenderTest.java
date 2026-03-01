package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.services.TelegramSender;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verify;
import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TelegramSenderTest {

    @Mock
    private TelegramBot telegramBot;

    private TelegramSender telegramSender;

    @Captor
    private ArgumentCaptor<SendMessage> sendMessageCaptor;

    @BeforeEach
    void setup(){
        telegramSender = new TelegramSender(telegramBot);
    }

    @Test
    void sentMessageTest(){
        //Arrange
        Long chatId = 12345L;
        String message = "Test message";
        when(telegramBot.execute(any(SendMessage.class))).thenReturn(null);

        //Act
        telegramSender.sendMsg(chatId, message);

        //Assert
        verify(telegramBot).execute(sendMessageCaptor.capture());
        SendMessage captured = sendMessageCaptor.getValue();
        assertThat(captured.getParameters().get("chat_id")).isEqualTo(chatId);
        assertThat(captured.getParameters().get("text")).isEqualTo(message);
    }

    @Test
    void handleExceptionTest(){
        //Arrange
        Long chatId = 12345L;
        String message = "Test message";
        when(telegramBot.execute(any(SendMessage.class))).thenThrow(new RuntimeException("Telegram error"));

        //Act
        telegramSender.sendMsg(chatId, message);

        //Assert
        verify(telegramBot).execute(any(SendMessage.class));
    }
}
