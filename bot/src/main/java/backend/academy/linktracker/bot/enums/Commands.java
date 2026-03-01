package backend.academy.linktracker.bot.enums;

import java.util.Arrays;
import lombok.Getter;

@Getter
public enum Commands {
    START("/start", "Начало общения с ботом"),
    HELP("/help", "Показать список доступных команд"),
    TRACK("/track", "Начать отслеживание ссылки"),
    UNTRACK("/untrack", "прекратить отслеживание ссылки"),
    LIST("/list", "вывести список всех ссылок, отслеживаемых пользователем"),
    CANCEL("/cancel", "отменить текущаю операцию");

    private final String command;
    private final String description;

    Commands(String command, String description) {
        this.command = command;
        this.description = description;
    }

    public String getCommandWithoutSlash() {
        return command.substring(1);
    }

    public static Commands fromCommand(String commandText) {
        String normalizedCommand = commandText.toLowerCase();
        return Arrays.stream(values())
                .filter(cmd -> cmd.command.equals(normalizedCommand))
                .findFirst()
                .orElse(null);
    }
}
