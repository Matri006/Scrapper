package backend.academy.linktracker.scrapper.repositories;

import backend.academy.linktracker.scrapper.entity.Chat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class ChatRepository {

    private final Map<Long, Chat> chats = new ConcurrentHashMap<>();

    public void save(Chat chat) {
        chats.put(chat.getId(), chat);
    }

    public boolean exists(Long chatId) {
        return chats.containsKey(chatId);
    }

    public void removeChat(Long chatId) {
        chats.remove(chatId);
    }
}
