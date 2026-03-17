package backend.academy.linktracker.bot.services;

import backend.academy.linktracker.bot.enums.Commands;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.botcommandscope.BotCommandScopeDefault;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.BaseResponse;
import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class CommandRegistrator {
    private final TelegramBot telegramBot;

    @PostConstruct
    public void registerCommands() {
        BotCommand[] commands = Arrays.stream(Commands.values())
                .map(cmd -> new BotCommand(cmd.getCommandWithoutSlash(), cmd.getDescription()))
                .toArray(BotCommand[]::new);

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
}
