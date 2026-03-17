package backend.academy.linktracker.bot.services;

import backend.academy.linktracker.bot.enums.BotState;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class StateService {
    private final Map<Long, BotState> userStates = new ConcurrentHashMap<>();
    private final Map<Long, String> links = new ConcurrentHashMap<>();

    public BotState getState(Long chatId) {
        return userStates.getOrDefault(chatId, BotState.IDLE);
    }

    public void setState(Long chatId, BotState state) {
        userStates.put(chatId, state);
    }

    public void reset(Long chatId) {
        userStates.remove(chatId);
        links.remove(chatId);
    }

    public void setLink(Long chatId, String link) {
        links.put(chatId, link);
    }

    public String getLink(Long chatId) {
        return links.get(chatId);
    }
}
