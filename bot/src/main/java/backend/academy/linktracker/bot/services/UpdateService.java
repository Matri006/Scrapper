package backend.academy.linktracker.bot.services;

import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.services.handlers.DefaultHandler;
import backend.academy.linktracker.bot.services.handlers.Handler;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UpdateService {
    private final List<Handler> handlers;
    private final DefaultHandler defaultHandler;
    private final TelegramSender sender;
    private Map<Commands, Handler> commandHandlers;
    private final StateService stateService;

    @PostConstruct
    public void init() {
        commandHandlers = handlers.stream()
                .filter(h -> h.getCommand() != null)
                .collect(Collectors.toMap(Handler::getCommand, Function.identity()));
    }

    public void dispatch(Long chatId, String text, Commands command) {
        BotState currentState = stateService.getState(chatId);
        logDebug(chatId, text, command, currentState);
        if (isInNonIdleState(currentState)) {
            handleNonIdleState(chatId, text, command, currentState);
        } else {
            handleIdleState(chatId, text, command);
        }
    }

    private void handleNonIdleState(Long chatId, String text, Commands command, BotState currentState) {
        if (isCancelCommand(command)) {
            handleCancelCommand(chatId, text);
            return;
        }

        if (tryHandleByStateHandler(chatId, text, currentState)) {
            return;
        }

        handleUnhandledState(chatId, text, currentState);
    }

    private void handleIdleState(Long chatId, String text, Commands command) {
        if (isUnknownCommand(command)) {
            handleUnknownCommand(chatId, text);
            return;
        }

        logCommandProcessing(chatId, command);
        executeCommandHandler(chatId, command);
    }

    private boolean isInNonIdleState(BotState state) {
        return state != BotState.IDLE;
    }

    private boolean isCancelCommand(Commands command) {
        return command == Commands.CANCEL;
    }

    private boolean isUnknownCommand(Commands command) {
        return command == null;
    }

    private void handleCancelCommand(Long chatId, String text) {
        Handler cancelHandler = commandHandlers.get(Commands.CANCEL);
        if (cancelHandler != null) {
            cancelHandler.handle(chatId, text);
        }
    }

    private boolean tryHandleByStateHandler(Long chatId, String text, BotState currentState) {
        for (Handler handler : handlers) {
            if (handler.supports(currentState)) {
                handler.handle(chatId, text);
                return true;
            }
        }
        return false;
    }

    private void handleUnhandledState(Long chatId, String text, BotState currentState) {
        log.warn("Нет хендлера для состояния {}", currentState);
        stateService.reset(chatId);
        defaultHandler.handle(chatId, text);
    }

    private void handleUnknownCommand(Long chatId, String text) {
        log.atWarn()
                .setMessage("Неизвестная команда")
                .addKeyValue("chatId", chatId)
                .addKeyValue("command", "null")
                .log();
        defaultHandler.handle(chatId, text);
    }

    private void logCommandProcessing(Long chatId, Commands command) {
        log.atDebug()
                .setMessage("Обработка сообщения")
                .addKeyValue("chatId", chatId)
                .addKeyValue("command", command.name())
                .log();
    }

    private void executeCommandHandler(Long chatId, Commands command) {
        Handler handler = commandHandlers.get(command);
        if (handler != null) {
            handler.handle(chatId, "");
        } else {
            defaultHandler.handle(chatId, "");
        }
    }

    private void logDebug(Long chatId, String text, Commands command, BotState state) {
        log.atDebug()
                .setMessage("Обработка сообщения")
                .addKeyValue("chatId", chatId)
                .addKeyValue("command", command != null ? command.name() : "null")
                .addKeyValue("text", text)
                .addKeyValue("state", state)
                .log();
    }
}
