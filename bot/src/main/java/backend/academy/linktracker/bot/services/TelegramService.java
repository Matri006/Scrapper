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
    private final UpdateService updateService;
    private final CommandRegistrator commandRegistrator;

    @PostConstruct
    public void init() {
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
                            updateService.dispatch(chatId, cmdText, command);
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
}
