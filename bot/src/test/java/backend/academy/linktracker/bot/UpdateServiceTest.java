package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.services.StateService;
import backend.academy.linktracker.bot.services.TelegramSender;
import backend.academy.linktracker.bot.services.UpdateService;
import backend.academy.linktracker.bot.services.handlers.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateServiceTest {

    @Mock
    private StartHandler startHandler;

    @Mock
    private HelpHandler helpHandler;

    @Mock
    private TrackHandler trackHandler;

    @Mock
    private UntrackHandler untrackHandler;

    @Mock
    private ListHandler listHandler;

    @Mock
    private CancelHandler cancelHandler;

    @Mock
    private DefaultHandler defaultHandler;

    @Mock
    private TelegramSender telegramSender;

    @Mock
    private StateService stateService;

    private UpdateService updateService;

    @BeforeEach
    void setUp() {
        when(startHandler.getCommand()).thenReturn(Commands.START);
        when(helpHandler.getCommand()).thenReturn(Commands.HELP);
        when(trackHandler.getCommand()).thenReturn(Commands.TRACK);
        when(untrackHandler.getCommand()).thenReturn(Commands.UNTRACK);
        when(listHandler.getCommand()).thenReturn(Commands.LIST);
        when(cancelHandler.getCommand()).thenReturn(Commands.CANCEL);
        List<Handler> handlers = List.of(
            startHandler, helpHandler, trackHandler,
            untrackHandler, listHandler, cancelHandler, defaultHandler
        );
        updateService = new UpdateService(handlers, defaultHandler, telegramSender, stateService);
    }

    @Test
    void testStartCommand() {
        Long chatId = 12345L;
        String text = "/start";
        when(stateService.getState(chatId)).thenReturn(BotState.IDLE);
        updateService.dispatch(chatId, text, Commands.START);
        verify(startHandler).handle(chatId, "");
        verifyNoInteractions(helpHandler, trackHandler, untrackHandler, listHandler, cancelHandler);
    }

    @Test
    void testTrackCommandStartsDialog() {
        Long chatId = 12345L;
        String text = "/track";
        when(stateService.getState(chatId)).thenReturn(BotState.IDLE);
        updateService.dispatch(chatId, text, Commands.TRACK);
        verify(trackHandler).handle(chatId, "");
        verify(stateService).setState(chatId, BotState.WAITING_LINK);
    }

    @Test
    void testUnknownCommand() {
        Long chatId = 12345L;
        String text = "/unknown";
        when(stateService.getState(chatId)).thenReturn(BotState.IDLE);
        updateService.dispatch(chatId, text, null);
        verify(defaultHandler).handle(chatId, text);
    }

    @Test
    void testCancelCommandDuringDialog() {
        Long chatId = 12345L;
        String text = "/cancel";
        when(stateService.getState(chatId)).thenReturn(BotState.WAITING_LINK);
        updateService.dispatch(chatId, text, Commands.CANCEL);
        verify(cancelHandler).handle(chatId, text);
        verify(stateService).reset(chatId);
    }
}
