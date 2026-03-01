package backend.academy.linktracker.bot.services;

import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.enums.Responses;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramService {
    private final TelegramBot telegramBot;
    private final ScrapperService scrapperService;
    private static final String DEFAULT_RESPONSE = "Такой команды не существует!\n" + "Пожалуйста, повторите запрос";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @PostConstruct
    public void init() {
        setBotCommands();
        startListening();
        log.atInfo()
                .setMessage("Бот запущен")
                .addKeyValue("status", "success")
                .addKeyValue("timestamp", System.currentTimeMillis())
                .log();
    }

    private void startListening() {
        telegramBot.setUpdatesListener(
                updates -> {
                    for (Update update : updates) {
                        if (update.message() == null) {
                            log.atDebug()
                                    .setMessage("Пропущено обновление - нет сообщения")
                                    .addKeyValue("updatedId", update.updateId())
                                    .log();
                            continue;
                        }
                        if (update.message() != null && update.message().text() != null) {
                            Long chatId = update.message().chat().id();
                            String cmdText = update.message().text().trim();
                            Commands command = Commands.fromCommand(cmdText);
                            log.atInfo()
                                    .setMessage("Получено сообщение")
                                    .addKeyValue("chatId", chatId)
                                    .addKeyValue("command", command)
                                    .addKeyValue("rawText", cmdText)
                                    .addKeyValue(
                                            "username", update.message().chat().username())
                                    .addKeyValue(
                                            "firstname", update.message().chat().firstName())
                                    .log();
                            handleMessage(chatId, command);
                        }
                    }
                    return UpdatesListener.CONFIRMED_UPDATES_ALL;
                },
                e -> {
                    log.atError()
                            .setMessage("Ошибка при получении обновлений")
                            .addKeyValue("errorType", e.getClass().getSimpleName())
                            .addKeyValue("errorMessage", e.getMessage())
                            .log();
                });
    }

    public void handleMessage(Long chatId, Commands command) {
        if (command == null) {
            log.atWarn()
                    .setMessage("Неизвестная команда")
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("command", "null")
                    .log();
            sendMsg(chatId, DEFAULT_RESPONSE);
        } else {
            log.atDebug()
                    .setMessage("Обработка сообщения")
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("command", command.name())
                    .log();
            handleCommand(chatId, command);
        }
    }

    public void handleCommand(Long chatId, Commands command) {
        String msg = null;
        switch (command) {
            case START:
                msg = Responses.START_RESPONSE.getAnswer();
                executor.submit(() -> {
                    try {
                        scrapperService.registerChat(chatId);
                    } catch (Exception e) {
                        log.error("Ошибка при регистрации чата в Scrapper", e);
                    }
                });
            break;
            case HELP:
                msg = Responses.HELP_RESPONSE.getAnswer();
                break;
            default:
                msg = DEFAULT_RESPONSE;
                log.atInfo()
                        .setMessage("Получена неизвестная команда")
                        .addKeyValue("chatId", chatId)
                        .addKeyValue("command", command.name())
                        .log();
        }
        sendMsg(chatId, msg);
    }

    public void sendMsg(Long chatId, String msg) {
        SendMessage request = new SendMessage(chatId, msg);
        try {
            telegramBot.execute(request);
            log.atDebug()
                    .setMessage("Сообщение успешно отправлено")
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("messageLength", msg.length())
                    .addKeyValue("messagePreview", msg.substring(0, Math.min(msg.length(), 50)))
                    .log();
        } catch (Exception e) {
            log.atError()
                    .setMessage("Ошибка при отправке сообщения")
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("errorType", e.getClass().getSimpleName())
                    .addKeyValue("errorMessage", e.getMessage())
                    .log();
        }
    }

    private void setBotCommands() {
        BotCommand[] commands = getAllCommands().toArray(BotCommand[]::new);
        SetMyCommands setMyCommands = new SetMyCommands(commands);
        setMyCommands.scope(new BotCommandScopeDefault());
        BaseResponse response = telegramBot.execute(setMyCommands);
        if (response.isOk()) {
            log.atInfo()
                    .setMessage("Команды бота успешно установлены")
                    .addKeyValue("commandsCount", commands.length)
                    .addKeyValue(
                            "commands",
                            Arrays.stream(commands).map(BotCommand::command).collect(Collectors.joining(", ")))
                    .log();
        } else {
            log.atError()
                    .setMessage("Ошибка при установке команд")
                    .addKeyValue("errorCode", response.errorCode())
                    .addKeyValue("commandsCount", commands.length)
                    .log();
        }
    }

    private List<BotCommand> getAllCommands() {
        return Arrays.stream(Commands.values())
                .map(cmd -> new BotCommand(cmd.getCommandWithoutSlash(), cmd.getDescription()))
                .collect(Collectors.toList());
    }

    public String getDefaultResponse() {
        return DEFAULT_RESPONSE;
    }
}
