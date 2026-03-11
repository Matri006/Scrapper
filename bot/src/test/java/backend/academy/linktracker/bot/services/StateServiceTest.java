package backend.academy.linktracker.bot.services;

import backend.academy.linktracker.bot.enums.BotState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;

class StateServiceTest {

    private StateService stateService;
    private final Long CHAT_ID = 12345L;
    private final Long ANOTHER_CHAT_ID = 67890L;

    @BeforeEach
    void setUp() {
        stateService = new StateService();
    }

    @Test
    void getStateTest() {
        BotState state = stateService.getState(CHAT_ID);
        assertEquals(BotState.IDLE, state);
    }

    @Test
    void saveStateTest() {
        stateService.setState(CHAT_ID, BotState.WAITING_LINK);

        BotState state = stateService.getState(CHAT_ID);
        assertEquals(BotState.WAITING_LINK, state);
    }

    @Test
    void shouldNotAffectOtherChatsTest() {
        stateService.setState(CHAT_ID, BotState.WAITING_LINK);

        BotState state1 = stateService.getState(CHAT_ID);
        BotState state2 = stateService.getState(ANOTHER_CHAT_ID);

        assertEquals(BotState.WAITING_LINK, state1);
        assertEquals(BotState.IDLE, state2);
    }

    @Test
    void removeStateAndLinkTest() {
        stateService.setState(CHAT_ID, BotState.WAITING_TAGS);
        stateService.setLink(CHAT_ID, "https://test.com");

        stateService.reset(CHAT_ID);

        assertEquals(BotState.IDLE, stateService.getState(CHAT_ID));
        assertNull(stateService.getLink(CHAT_ID));
    }

    @Test
    void resetTest() {
        stateService.setState(CHAT_ID, BotState.WAITING_TAGS);
        stateService.setLink(CHAT_ID, "https://test.com");
        stateService.setState(ANOTHER_CHAT_ID, BotState.WAITING_LINK);
        stateService.setLink(ANOTHER_CHAT_ID, "https://another.com");

        stateService.reset(CHAT_ID);

        assertEquals(BotState.IDLE, stateService.getState(CHAT_ID));
        assertNull(stateService.getLink(CHAT_ID));
        assertEquals(BotState.WAITING_LINK, stateService.getState(ANOTHER_CHAT_ID));
        assertEquals("https://another.com", stateService.getLink(ANOTHER_CHAT_ID));
    }

    @Test
    void setLinkTest() {
        String link = "https://github.com/test";

        stateService.setLink(CHAT_ID, link);

        assertEquals(link, stateService.getLink(CHAT_ID));
    }

    @Test
    void getLinkTest() {
        assertNull(stateService.getLink(CHAT_ID));
    }

    @Test
    void setLinkShouldNotAffectOtherChatsTest() {
        String link1 = "https://github.com/test1";
        String link2 = "https://github.com/test2";

        stateService.setLink(CHAT_ID, link1);
        stateService.setLink(ANOTHER_CHAT_ID, link2);

        assertEquals(link1, stateService.getLink(CHAT_ID));
        assertEquals(link2, stateService.getLink(ANOTHER_CHAT_ID));
    }
}
