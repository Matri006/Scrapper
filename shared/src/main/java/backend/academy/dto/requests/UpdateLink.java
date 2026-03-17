package backend.academy.dto.requests;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateLink {
    private Long chatId;
    private String url;
    private String description;
    private LocalDateTime updatedAt;
}
