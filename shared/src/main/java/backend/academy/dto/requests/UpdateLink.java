package backend.academy.dto.requests;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class UpdateLink {
    private Long chatId;
    private String url;
    private String description;
    private LocalDateTime updatedAt;
}
