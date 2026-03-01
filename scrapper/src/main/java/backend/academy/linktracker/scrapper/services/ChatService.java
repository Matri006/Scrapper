package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ChatRepository chatRepository;

    public void register(Long chatId){
        if(chatRepository.exists(chatId)){
            log.atWarn().setMessage("Чат уже зарегистрирован").log();
        } else {
            chatRepository.save(new Chat(chatId));
            log.atInfo()
                .setMessage("Чат зарегистрован")
                .addKeyValue("chatId", chatId).log();
        }
    }
    public void remove(Long chatId){
        if(!chatRepository.exists(chatId)){
            log.atWarn().setMessage("Чат не найден").log();
        } else {
            chatRepository.removeChat(chatId);
            log.atInfo()
                .setMessage("Чат удалён")
                .addKeyValue("chatId", chatId)
                .log();
        }
    }
}
