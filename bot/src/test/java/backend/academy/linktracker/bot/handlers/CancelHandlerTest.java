package backend.academy.linktracker.bot.handlers;

import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
import backend.academy.linktracker.bot.services.StateService;
import backend.academy.linktracker.bot.services.TelegramSender;
import backend.academy.linktracker.bot.services.handlers.CancelHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CancelHandlerTest {

    @Mock
    private TelegramSender telegramSender;

    @Mock
    private StateService stateService;

    private CancelHandler cancelHandler;
    private final Long CHAT_ID = 12345L;

    @BeforeEach
    void setUp() {
        cancelHandler = new CancelHandler(telegramSender, stateService);
    }

    @Test
    void getCancelCommandTest() {
        assert cancelHandler.getCommand() == Commands.CANCEL;
    }

    @Test
    void handleResetStateAndSendMessageTest() {
        cancelHandler.handle(CHAT_ID, "");

        verify(stateService).reset(CHAT_ID);
        verify(telegramSender).sendMsg(CHAT_ID, Responses.CANCEL_RESPONSE.getAnswer());
    }

    @Test
    void supportsAlwaysReturnFalseTest() {
        assert !cancelHandler.supports(BotState.IDLE);
        assert !cancelHandler.supports(BotState.WAITING_LINK);
        assert !cancelHandler.supports(BotState.WAITING_TAGS);
    }
}
