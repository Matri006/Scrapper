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
        log.atInfo().setMessage("Бот запущен").addKeyValue("status", "success").log();
    }

    private void startListening() {
        telegramBot.setUpdatesListener(
                updates -> {
                    for (Update update : updates) {
                        if (update.message() == null) {
                            log.debug("Пропущено обновление - нет сообщения", "updateId", update.updateId());
                            continue;
                        }
                        if (update.message() != null && update.message().text() != null) {
                            Long chatId = update.message().chat().id();
                            String cmdText = update.message().text().trim();
                            Commands command = Commands.fromCommand(cmdText);
                            log.info(
                                    "Получено сообщение",
                                    "chatId",
                                    chatId,
                                    "command",
                                    command,
                                    "rawText",
                                    cmdText,
                                    "username",
                                    update.message().chat().username(),
                                    "firstName",
                                    update.message().chat().firstName());
                            handleMessage(chatId, command);
                        }
                    }
                    return UpdatesListener.CONFIRMED_UPDATES_ALL;
                },
                e -> {
                    log.error(
                            "Ошибка при получении обновлений",
                            "errorType",
                            e.getClass().getSimpleName(),
                            "errorMessage",
                            e.getMessage());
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
            return;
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
            log.debug(
                    "Сообщение успешно отправлено",
                    "chatId",
                    chatId,
                    "messageLength",
                    msg.length(),
                    "messagePreview",
                    msg.substring(0, Math.min(msg.length(), 50)));
        } catch (Exception e) {
            log.error(
                    "Ошибка при отправке сообщения",
                    "chatId",
                    chatId,
                    "errorType",
                    e.getClass().getSimpleName(),
                    "errorMessage",
                    e.getMessage());
        }
    }

    private void setBotCommands() {
        BotCommand[] commands = getAllCommands().toArray(BotCommand[]::new);
        SetMyCommands setMyCommands = new SetMyCommands(commands);
        setMyCommands.scope(new BotCommandScopeDefault());
        BaseResponse response = telegramBot.execute(setMyCommands);
        if (response.isOk()) {
            log.info(
                    "Команды бота успешно установлены",
                    "commandsCount",
                    commands.length,
                    "commands",
                    Arrays.stream(commands).map(BotCommand::command).collect(Collectors.joining(", ")));
        } else {
            log.error(
                    "Ошибка при установке команд", "errorCode", response.errorCode(), "commandsCount", commands.length);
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
