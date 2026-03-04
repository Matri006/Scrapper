package backend.academy.linktracker.scrapper.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class StackOverflowResponse {
    private List<Item> items;
}
