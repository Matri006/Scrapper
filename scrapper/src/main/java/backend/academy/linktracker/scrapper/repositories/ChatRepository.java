package backend.academy.linktracker.scrapper.repositories;

import backend.academy.linktracker.scrapper.entity.Chat;
import java.util.Optional;

public interface ChatRepository {
    Optional<Chat> findById(Long id);

    void save(Chat chat);

    boolean exists(Long chatId);

    void removeChat(Long chatId);
}
