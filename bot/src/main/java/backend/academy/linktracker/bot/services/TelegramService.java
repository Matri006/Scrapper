package backend.academy.linktracker.bot.services;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.botcommandscope.BotCommandScopeDefault;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.BaseResponse;
import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramService {
    private final TelegramBot telegramBot;
    private static final String DEFAULT_RESPONSE = "Такой команды не существует!\n" + "Пожалуйста, повторите запрос";

    @PostConstruct
    public void init() {
        setBotCommands();
        startListening();
        log.info("Бот запущен");
    }

    private void startListening() {
        telegramBot.setUpdatesListener(
                updates -> {
                    for (Update update : updates) {
                        if (update.message() == null) {
                            log.debug("Пропущено обновление {} - нет сообщения", update.updateId());
                            continue;
                        }
                        if (update.message() != null && update.message().text() != null) {
                            Long chatId = update.message().chat().id();
                            String cmdText = update.message().text().trim();
                            Commands command = Commands.fromCommand(cmdText);
                            log.info("Получено сообщение от chatId={}: '{}'", chatId, cmdText);
                            handleMessage(chatId, command);
                        }
                    }
                    return UpdatesListener.CONFIRMED_UPDATES_ALL;
                },
                e -> {
                    log.error("Ошибка при получении обновлений");
                });
    }

    public void handleMessage(Long chatId, Commands command) {
        if (command == null) {
            log.warn("Неизвестная команда от chatId={}: '{}'", chatId, command);
            handleDefaultCommand(chatId);
            return;
        } else {
            log.debug("Обработка сообщения от chatId={}: '{}'", chatId, command);
            handleCommand(chatId, command);
        }
    }

    private void handleCommand(Long chatId, Commands command) {
        switch (command) {
            case START:
                handleStartCommand(chatId);
                break;
            case HELP:
                handleHelpCommand(chatId);
                break;
            default:
                log.info("Получена неизвестная команда от chatId={}", chatId);
                handleDefaultCommand(chatId);
        }
    }

    public void handleStartCommand(Long chatId) {
        String msg = Responses.START_RESPONSE.getAnswer();
        sendMsg(chatId, msg);
    }

    public void sendMsg(Long chatId, String msg) {
        SendMessage request = new SendMessage(chatId, msg);
        try {
            telegramBot.execute(request);
            log.debug("Сообщение успешно отправлено в чат {}", chatId);
        } catch (Exception e) {
            log.error("Ошибка при отправке сообщения в чат {}: {}", chatId, e.getMessage());
        }
    }

    public void handleHelpCommand(Long chatId) {
        String msg = Responses.HELP_RESPONSE.getAnswer();
        sendMsg(chatId, msg);
    }

    public void handleDefaultCommand(Long chatId) {
        sendMsg(chatId, DEFAULT_RESPONSE);
    }

    private void setBotCommands() {
        BotCommand[] commands = getAllCommands().toArray(BotCommand[]::new);
        SetMyCommands setMyCommands = new SetMyCommands(commands);
        setMyCommands.scope(new BotCommandScopeDefault());
        BaseResponse response = telegramBot.execute(setMyCommands);
        if (response.isOk()) {
            log.debug("Команды бота успешно установлены ({} команд)", commands.length);
        } else {
            log.error("Ошибка при установке команд. Код ошибки: {}", response.errorCode());
        }
    }

    private List<BotCommand> getAllCommands() {
        return Arrays.stream(Commands.values())
                .map(cmd -> new BotCommand(cmd.getCommandWithoutSlash(), cmd.getDescription()))
                .collect(Collectors.toList());
    }
}
