package backend.academy.linktracker.bot.handlers;

import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.services.StateService;
import backend.academy.linktracker.bot.services.TelegramSender;
import backend.academy.linktracker.bot.services.handlers.UntrackHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UntrackHandlerTest {

    @Mock
    private TelegramSender telegramSender;

    @Mock
    private StateService stateService;

    private UntrackHandler untrackHandler;

    private final Long CHAT_ID = 12345L;

    @BeforeEach
    void setUp() {
        untrackHandler = new UntrackHandler(telegramSender, stateService, "http://localhost:8080");
    }

    @Test
    void getCommandShouldReturnUntrack() {
        assert untrackHandler.getCommand() == Commands.UNTRACK;
    }

    @Test
    void supportsShouldReturnTrueOnlyForWaitingState() {
        assert untrackHandler.supports(BotState.WAITING_UNTRACK_LINK);
        assert !untrackHandler.supports(BotState.IDLE);
    }

    @Test
    void handleIdleStateShouldAskForLink() {
        when(stateService.getState(CHAT_ID)).thenReturn(BotState.IDLE);

        untrackHandler.handle(CHAT_ID, "");

        verify(stateService).setState(CHAT_ID, BotState.WAITING_UNTRACK_LINK);
        verify(telegramSender).sendMsg(CHAT_ID, Responses.WAITING_LINK_MSG.getAnswer());
    }

    @Test
    void handleWaitingStateWithInvalidUrlShouldSendError() {
        when(stateService.getState(CHAT_ID)).thenReturn(BotState.WAITING_UNTRACK_LINK);

        untrackHandler.handle(CHAT_ID, "invalid_link");

        verify(telegramSender).sendMsg(CHAT_ID, Responses.INVALID_URL_MSG.getAnswer());

        verify(stateService, never()).reset(CHAT_ID);
    }

    @Test
    void handleDefaultStateShouldResetState() {
        when(stateService.getState(CHAT_ID)).thenReturn(BotState.IDLE);

        untrackHandler.handle(CHAT_ID, "");

        verify(stateService, never()).reset(CHAT_ID);
        verify(telegramSender).sendMsg(CHAT_ID, Responses.WAITING_LINK_MSG.getAnswer());
    }
}
