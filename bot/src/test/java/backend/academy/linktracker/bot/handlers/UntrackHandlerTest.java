package backend.academy.linktracker.bot.handlers;

import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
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

    private UntrackHandler untrackHandler;
    private final Long CHAT_ID = 12345L;

    @BeforeEach
    void setUp() {
        untrackHandler = new UntrackHandler(telegramSender, "http://localhost:8080");
    }

    @Test
    void returnUntrackCommandTest() {
        assert untrackHandler.getCommand() == Commands.UNTRACK;
    }

    @Test
    void shouldAlwaysReturnFalseTest() {
        assert !untrackHandler.supports(BotState.IDLE);
    }

    @Test
    void handleWithEmptyArgsTest() {
        untrackHandler.handle(CHAT_ID, "");
        verify(telegramSender).sendMsg(CHAT_ID, Responses.REQUEST_LINK_MSG.getAnswer());

        untrackHandler.handle(CHAT_ID, "   ");
        verify(telegramSender, times(2)).sendMsg(CHAT_ID, Responses.REQUEST_LINK_MSG.getAnswer());
    }

    @Test
    void handleWithWhitespaceArgsTest() {
        untrackHandler.handle(CHAT_ID, "   ");
        verify(telegramSender).sendMsg(CHAT_ID, Responses.REQUEST_LINK_MSG.getAnswer());
    }
}
