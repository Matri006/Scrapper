package backend.academy.linktracker.scrapper.entity;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Link {
    private Long id;
    private String url;
    private List<String> tags;
    private Long chatId;
    private LocalDateTime lastUpdated;
    private LocalDateTime lastChecked;
    private String type;

    public Link(String url, List<String> tags, Long chatId) {
        this.url = url;
        this.tags = tags;
        this.chatId = chatId;
        this.lastUpdated = LocalDateTime.now();
        this.lastChecked = LocalDateTime.now();
    }
}
