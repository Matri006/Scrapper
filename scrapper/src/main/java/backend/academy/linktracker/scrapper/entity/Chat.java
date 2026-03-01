package backend.academy.linktracker.scrapper.entity;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class Chat {
    private Long id;
    private LocalDateTime registredAt;

    public Chat(Long id){
        this.id = id;
        registredAt = LocalDateTime.now();
    }
}
