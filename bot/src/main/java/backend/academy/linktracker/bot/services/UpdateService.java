package backend.academy.linktracker.bot.services;


import backend.academy.linktracker.bot.enums.BotState;
import backend.academy.linktracker.bot.enums.Commands;
import backend.academy.linktracker.bot.services.handlers.DefaultHandler;
import backend.academy.linktracker.bot.services.handlers.Handler;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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
            .collect(Collectors.toMap(
                Handler::getCommand,
                Function.identity()
            ));
    }

    public void dispatch(Long chatId, String text, Commands command){
        BotState currentState = stateService.getState(chatId);
        log.atDebug()
            .setMessage("Обработка сообщения")
            .addKeyValue("chatId", chatId)
            .addKeyValue("command", command != null ? command.name() : "null")
            .addKeyValue("text", text)
            .addKeyValue("state", currentState)
            .log();
        if (currentState != BotState.IDLE) {
            if (command == Commands.CANCEL) {
                Handler cancelHandler = commandHandlers.get(Commands.CANCEL);
                if (cancelHandler != null) {
                    cancelHandler.handle(chatId, text);
                }
                return;
            }
            for (Handler handler : handlers) {
                if (handler.supports(currentState)) {
                    handler.handle(chatId, text);
                    return;
                }
            }
            log.warn("Нет хендлера для состояния {}", currentState);
            stateService.reset(chatId);
            defaultHandler.handle(chatId, text);
            return;
        }
        if(command == null){
            log.atWarn()
                .setMessage("Неизвестная команда")
                .addKeyValue("chatId", chatId)
                .addKeyValue("command", "null")
                .log();
            defaultHandler.handle(chatId, text);
            return;
        }
        log.atDebug()
            .setMessage("Обработка сообщения")
            .addKeyValue("chatId", chatId)
            .addKeyValue("command", command.name())
            .log();
        Handler handler = commandHandlers.get(command);
        if(handler != null){
            handler.handle(chatId, "");
        } else {
            defaultHandler.handle(chatId, "");
        }
    }
}
