package backend.academy.dto.responses;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LinkResponse {
    private Long id;
    private String url;
    private List<String> tags;
    private LocalDateTime updatedAt;

    public LinkResponse(Long id, String url, List<String> tags, LocalDateTime lastUpdated) {
        this.id = id;
        this.url = url;
        this.tags = tags;
        this.updatedAt = lastUpdated;
    }
}
