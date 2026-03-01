package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.services.CommandRegistrator;
import backend.academy.linktracker.bot.services.TelegramService;
import backend.academy.linktracker.bot.services.UpdateService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.request.GetUpdates;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class TelegramServiceTest {
    @Mock
    private TelegramBot telegramBot;

    @Mock
    private UpdateService updateService;

    @Mock
    private CommandRegistrator commandRegistrar;

    @Test
    void startListeningTest() {
        // Arrange
        TelegramService telegramService = new TelegramService(telegramBot, updateService, commandRegistrar);

        // Act
        telegramService.init();

        // Assert
        verify(telegramBot).setUpdatesListener((UpdatesListener) any(UpdatesListener.class), (GetUpdates) any());
    }
}
