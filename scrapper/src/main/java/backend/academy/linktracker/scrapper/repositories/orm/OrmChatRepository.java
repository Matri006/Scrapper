package backend.academy.linktracker.scrapper.repositories.orm;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.repositories.orm.jpa.JpaChatRepository;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository("OrmChatRepository")
@AllArgsConstructor
public class OrmChatRepository implements ChatRepository {
    private final JpaChatRepository repository;

    @Override
    public Optional<Chat> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public void save(Chat chat) {
        repository.save(chat);
    }

    @Override
    public boolean exists(Long chatId) {
        return repository.existsById(chatId);
    }

    @Override
    public void removeChat(Long chatId) {
        repository.deleteById(chatId);
    }
}
