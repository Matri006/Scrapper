package backend.academy.linktracker.scrapper.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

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
