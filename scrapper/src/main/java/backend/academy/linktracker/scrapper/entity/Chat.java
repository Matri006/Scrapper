package backend.academy.linktracker.scrapper.entity;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Chat {
    private Long id;
    private LocalDateTime registredAt;

    public Chat(Long id) {
        this.id = id;
        registredAt = LocalDateTime.now();
    }
}
