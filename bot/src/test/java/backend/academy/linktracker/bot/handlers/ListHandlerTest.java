package backend.academy.linktracker.bot.handlers;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.services.TelegramSender;
import backend.academy.linktracker.bot.services.handlers.ListHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class ListHandlerTest {

    @Mock
    private TelegramSender telegramSender;

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private RestClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    private ListHandler listHandler;
    private final Long CHAT_ID = 12345L;

    @BeforeEach
    void setUp() {
        listHandler = new ListHandler(telegramSender, "http://localhost:8080");
    }

    @Test
    void returnListCommandTest() {
        assert listHandler.getCommand() == Commands.LIST;
    }

    @Test
    void supportsAlwaysReturnFalseTest() {
        assert !listHandler.supports(BotState.IDLE);
    }
}
