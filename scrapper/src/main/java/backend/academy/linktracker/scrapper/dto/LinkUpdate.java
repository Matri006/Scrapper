package backend.academy.linktracker.scrapper.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LinkUpdate {
    private Long id;
    private String url;
    private String description;
    private List<Long> chatIds;
}
