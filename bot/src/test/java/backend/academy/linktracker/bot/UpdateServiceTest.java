package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.services.TelegramSender;
import backend.academy.linktracker.bot.services.UpdateService;
import backend.academy.linktracker.bot.services.handlers.DefaultHandler;
import backend.academy.linktracker.bot.services.handlers.HelpHandler;
import backend.academy.linktracker.bot.services.handlers.StartHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UpdateServiceTest {
    @Mock
    private StartHandler startHandler;

    @Mock
    private HelpHandler helpHandler;

    @Mock
    private DefaultHandler defaultHandler;

    @Mock
    private TelegramSender sender;

    private UpdateService updateService;

    @BeforeEach
    void setUp() {
        when(startHandler.getCommand()).thenReturn(Commands.START);
        when(helpHandler.getCommand()).thenReturn(Commands.HELP);
        updateService = new UpdateService(
            List.of(startHandler, helpHandler, defaultHandler),
            defaultHandler,
            sender
        );
        updateService.init();
    }

    @Test
    void startHandlerForStartCommandTest() {
        // Arrange
        Long chatId = 12345L;

        // Act
        updateService.dispatch(chatId, "/start", Commands.START);

        // Assert
        verify(startHandler).handle(chatId, "");
        verifyNoInteractions(helpHandler, defaultHandler);
    }

    @Test
    void helpHandlerForHelpCommandTest() {
        // Arrange
        Long chatId = 12345L;

        // Act
        updateService.dispatch(chatId, "/help", Commands.HELP);

        // Assert
        verify(helpHandler).handle(chatId, "");
        verifyNoInteractions(startHandler, defaultHandler);
    }

    @Test
    void defaultHandlerForUnknownCommandTest() {
        // Arrange
        Long chatId = 12345L;

        // Act
        updateService.dispatch(chatId, "unknown", null);

        // Assert
        verify(defaultHandler).handle(chatId, "unknown");
        verifyNoInteractions(startHandler, helpHandler);
    }
}
