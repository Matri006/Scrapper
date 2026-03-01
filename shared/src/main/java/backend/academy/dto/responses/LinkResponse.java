package backend.academy.dto.responses;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LinkResponse {
    private Long id;
    private String url;
    private List<String> tags;
    private LocalDateTime updatedAt;
    private LinkType link;

    public LinkResponse(Long id, String url, List<String> tags, LocalDateTime lastUpdated) {
        this.id = id;
        this.url = url;
        this.tags = tags;
        this.updatedAt = lastUpdated;
    }
}
