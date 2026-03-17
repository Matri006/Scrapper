package backend.academy.linktracker.bot.enums;

import java.util.Arrays;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public enum Responses {
    START_RESPONSE(
            Commands.START,
            "Привет!\nЯ бот, который отслеживает изменения на веб-страницах и оперативно информирует пользователя"),
    HELP_RESPONSE(Commands.HELP, "Список команд:\n" + getAllCommandsHelp()),
    CANCEL_RESPONSE(Commands.CANCEL, "Операция отменена"),
    EMPTY_LIST_RESPONSE(Commands.LIST, "У вас пока нет отслеживаемых ссылок"),
    EMPTY_TAG_RESPONSE(Commands.LIST, "Нет ссылок с тегом '%s'."),
    HEADER_RESPONSE(Commands.LIST, "Ваши отслеживаемые ссылки:\n\n"),
    ERROR_RESPONSE(null, "Произошла ошибка при получении списка ссылок. Попробуйте позже"),
    FILTER_RESPONSE(Commands.LIST, "Фильтр по тегу: %s\n\n"),
    NO_TAG_RESPONSE(Commands.LIST, "без тегов"),
    NO_UPDATES_RESPONSE(Commands.LIST, "не обновлялась"),
    WAITING_LINK_MSG(Commands.TRACK, "Отправьте ссылку, которую хотите отслеживать:"),
    WAITING_TAGS_MSG(Commands.TRACK, "Отправьте теги через запятую (или отправьте '-' если теги не нужны):"),
    CANCEL_MSG(Commands.TRACK, "Отслеживание ссылки отменено."),
    SUCCESS_MSG(Commands.TRACK, "Ссылка %s успешно добавлена в отслеживание с тегами: %s"),
    ALREADY_TRACKING_MSG(Commands.TRACK, "Ссылка %s уже отслеживается!"),
    ERROR_MSG(Commands.TRACK, "Произошла ошибка при добавлении ссылки. Попробуйте позже."),
    DEFAULT_ERROR_MSG(Commands.TRACK, "Произошла ошибка. Начните заново с /track"),
    INVALID_URL_MSG(Commands.TRACK, "Некорректная ссылка. Попробуйте снова:"),
    REQUEST_LINK_MSG(Commands.UNTRACK, "Отправьте ссылку, которую хотите перестать отслеживать:"),
    SUCCESS_UNTRACK_MSG(Commands.UNTRACK, "Ссылка %s удалена из отслеживания."),
    NOT_FOUND_MSG(Commands.UNTRACK, "Ссылка %s не найдена в вашем списке."),
    ERROR_UNTRACK_MSG(Commands.UNTRACK, "Произошла ошибка при удалении ссылки."),
    LINK_NOT_FOUND_MSG(Commands.UNTRACK, "Такой ссылки нет среди отслеживаемых");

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
