package backend.academy.linktracker.scrapper.formatter;

import backend.academy.linktracker.scrapper.dto.UpdateDetails;
import org.springframework.stereotype.Component;

@Component
public class UpdateMessageFormatter {
    public String format(UpdateDetails details) {
        StringBuilder message = new StringBuilder();

        message.append("Новое обновление!\n\n");

        switch (details.getType()) {
            case ISSUE -> message.append("Issue\n");
            case PR -> message.append("Pull Request\n");
            case ANSWER -> message.append("Ответ\n");
            case COMMENT -> message.append("Комментарий\n");
        }

        message.append("\n");
        message.append("Автор: ").append(nullSafe(details.getAuthor())).append("\n");
        message.append("Заголовок: ").append(nullSafe(details.getTitle())).append("\n");
        message.append("Дата: ").append(details.getCreatedAt()).append("\n");

        if (details.getPreview() != null && !details.getPreview().isBlank()) {
            message.append("\nОписание:\n");
            message.append(trim(details.getPreview()));
        }

        return message.toString();
    }

    private String nullSafe(String value) {
        return value == null ? "—" : value;
    }

    private String trim(String text) {
        int maxLength = 200;
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }
}
