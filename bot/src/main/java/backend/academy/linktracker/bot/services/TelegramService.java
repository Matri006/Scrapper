package backend.academy.linktracker.bot.services;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramService {
    private final TelegramBot telegramBot;

    @PostConstruct
    public void init(){
        telegramBot.setUpdatesListener(updates -> {
            for(Update update: updates){
                if(update.message() != null && update.message().text() != null){
                    Long chatId = update.message().chat().id();
                    String cmdText = update.message().text().trim();
                    //todo логи
                    handleCommand(chatId, cmdText);
                }
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
        //todo логи
    }

    private void handleCommand(Long chatId, String command){
        switch (command.toLowerCase()){
            case "/start":
                handleStartCommand(chatId);
                break;
            case "/help":
                handleHelpCommand(chatId);
                break;
            default:
                handleDefaultCommand(chatId);

        }
    }

    private void handleStartCommand(Long chatId){
        String msg = "Привет" + "!\n Я бот, который отслеживает изменения на веб-страницах и оперативно информирует пользователя";
        sendMsg(chatId, msg);
    }
    private void sendMsg(Long chatId, String msg){
        SendMessage request = new SendMessage(chatId, msg);
        telegramBot.execute(request);
    }
    private void handleHelpCommand(Long chatId){
        String msg = "Список команд:\n" +
            "/start - начало общения\n" +
            "/help - помощь";
        sendMsg(chatId, msg);
    }
    private void handleDefaultCommand(Long chatId){
        String msg = "Такой команды не существует!\n" +
            "Пожалуйста, повторите запрос";
        sendMsg(chatId, msg);
    }

}
