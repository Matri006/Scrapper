package backend.academy.linktracker.bot.services;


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
