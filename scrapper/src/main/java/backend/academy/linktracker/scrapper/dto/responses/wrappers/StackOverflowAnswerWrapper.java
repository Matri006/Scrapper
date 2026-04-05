package backend.academy.linktracker.scrapper.dto.responses.wrappers;

import backend.academy.linktracker.scrapper.dto.responses.StackOverflowAnswerResponse;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class StackOverflowAnswerWrapper {
    private List<StackOverflowAnswerResponse> items;
}
