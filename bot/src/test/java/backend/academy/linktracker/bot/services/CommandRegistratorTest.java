package backend.academy.linktracker.bot.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.pengrad.telegrambot.TelegramBot;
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
class CommandRegistratorTest {

    @Mock
    private TelegramBot telegramBot;

    @Mock
    private BaseResponse baseResponse;

    @Captor
    private ArgumentCaptor<SetMyCommands> commandCaptor;

    private CommandRegistrator commandRegistrator;

    @BeforeEach
    void setUp() {
        commandRegistrator = new CommandRegistrator(telegramBot);
    }

    @Test
    void shouldRegisterAllCommandsTest() {
        when(telegramBot.execute(any(SetMyCommands.class))).thenReturn(baseResponse);
        when(baseResponse.isOk()).thenReturn(true);

        commandRegistrator.registerCommands();

        verify(telegramBot).execute(commandCaptor.capture());
        SetMyCommands capturedCommand = commandCaptor.getValue();

        assert capturedCommand != null;
    }

    @Test
    void shouldLogErrorTest() {
        when(telegramBot.execute(any(SetMyCommands.class))).thenReturn(baseResponse);
        when(baseResponse.isOk()).thenReturn(false);
        when(baseResponse.errorCode()).thenReturn(400);

        commandRegistrator.registerCommands();

        verify(telegramBot).execute(any(SetMyCommands.class));
    }
}
