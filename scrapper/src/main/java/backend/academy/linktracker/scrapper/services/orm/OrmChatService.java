package backend.academy.linktracker.scrapper.services.orm;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.services.interfaces.ChatService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(name = "app.access-type", havingValue = "ORM")
public class OrmChatService implements ChatService {
    private final ChatRepository chatRepository;

    public OrmChatService(@Qualifier("OrmChatRepository") ChatRepository chatRepository){
        this.chatRepository = chatRepository;
    }

    @Override
    @Transactional
    public void register(Long chatId) {
        if (chatRepository.exists(chatId)) {
            log.atWarn()
                .setMessage("Чат уже зарегистрирован")
                .addKeyValue("chatId", chatId)
                .log();
            return;
        }

        chatRepository.save(new Chat(chatId));

        log.atInfo()
            .setMessage("Чат зарегистрирован")
            .addKeyValue("chatId", chatId)
            .log();
    }

    @Override
    @Transactional
    public void remove(Long chatId) {
        if (!chatRepository.exists(chatId)) {
            log.atWarn()
                .setMessage("Чат не найден")
                .addKeyValue("chatId", chatId)
                .log();
            return;
        }

        chatRepository.removeChat(chatId);

        log.atInfo()
            .setMessage("Чат удалён")
            .addKeyValue("chatId", chatId)
            .log();
    }
}
