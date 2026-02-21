package backend.academy.linktracker.bot.services;

import java.util.Arrays;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public enum Responses {
    START_RESPONSE(
            Commands.START,
            "Привет!\nЯ бот, который отслеживает изменения на веб-страницах и оперативно информирует пользователя"),
    HELP_RESPONSE(Commands.HELP, "Список команд:\n" + getAllCommandsHelp());

    private final Commands command;
    private final String answer;

    Responses(Commands command, String answer) {
        this.command = command;
        this.answer = answer;
    }

    private static String getAllCommandsHelp() {
        return Arrays.stream(Commands.values())
                .map(cmd -> String.format("%s - %s", cmd.getCommand(), cmd.getDescription()))
                .collect(Collectors.joining("\n"));
    }
}
