package backend.academy.linktracker.bot.handlers;

import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.services.StateService;
import backend.academy.linktracker.bot.services.TelegramSender;
import backend.academy.linktracker.bot.services.handlers.TrackHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackHandlerTest {

    @Mock
    private TelegramSender telegramSender;

    @Mock
    private StateService stateService;

    private TrackHandler trackHandler;
    private final Long CHAT_ID = 12345L;

    @BeforeEach
    void setUp() {
        trackHandler = new TrackHandler(telegramSender, stateService, "http://localhost:8080");
    }

    @Test
    void returnTrackCommandTest() {
        assert trackHandler.getCommand() == Commands.TRACK;
    }

    @Test
    void shouldReturnTrueForWaitingStatesTest() {
        assert trackHandler.supports(BotState.WAITING_LINK);
        assert trackHandler.supports(BotState.WAITING_TAGS);
        assert !trackHandler.supports(BotState.IDLE);
    }

    @Test
    void shouldSetWaitingLinkStateTest() {
        when(stateService.getState(CHAT_ID)).thenReturn(BotState.IDLE);

        trackHandler.handle(CHAT_ID, "");

        verify(stateService).setState(CHAT_ID, BotState.WAITING_LINK);
        verify(telegramSender).sendMsg(CHAT_ID, Responses.WAITING_LINK_MSG.getAnswer());
    }

    @Test
    void shouldSendErrorMessageTest() {
        when(stateService.getState(CHAT_ID)).thenReturn(BotState.WAITING_LINK);

        trackHandler.handle(CHAT_ID, "invalid-url");

        verify(telegramSender).sendMsg(CHAT_ID, Responses.INVALID_URL_MSG.getAnswer());
        verify(stateService, never()).setLink(anyLong(), anyString());
    }

    @Test
    void handleWithValidUrlTest() {
        when(stateService.getState(CHAT_ID)).thenReturn(BotState.WAITING_LINK);

        trackHandler.handle(CHAT_ID, "https://github.com/user/repo");

        verify(stateService).setLink(CHAT_ID, "https://github.com/user/repo");
        verify(stateService).setState(CHAT_ID, BotState.WAITING_TAGS);
        verify(telegramSender).sendMsg(CHAT_ID, Responses.WAITING_TAGS_MSG.getAnswer());
    }

    @Test
    void handleWithValidUrl2Test() {
        when(stateService.getState(CHAT_ID)).thenReturn(BotState.WAITING_LINK);

        trackHandler.handle(CHAT_ID, "https://stackoverflow.com/questions/123");

        verify(stateService).setLink(CHAT_ID, "https://stackoverflow.com/questions/123");
        verify(stateService).setState(CHAT_ID, BotState.WAITING_TAGS);
        verify(telegramSender).sendMsg(CHAT_ID, Responses.WAITING_TAGS_MSG.getAnswer());
    }
}
