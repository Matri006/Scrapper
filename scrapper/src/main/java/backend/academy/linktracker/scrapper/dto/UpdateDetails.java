package backend.academy.linktracker.scrapper.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class UpdateDetails {
    Type type;
    String title;
    String author;
    LocalDateTime createdAt;
    String preview;
    Long chatId;
}
