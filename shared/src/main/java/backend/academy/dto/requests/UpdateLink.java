package backend.academy.dto.requests;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateLink {
    private Long chatId;
    private String url;
    private String description;
    private LocalDateTime updatedAt;
}
