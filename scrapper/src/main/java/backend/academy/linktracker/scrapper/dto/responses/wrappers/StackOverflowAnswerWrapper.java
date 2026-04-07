package backend.academy.linktracker.scrapper.dto.responses.wrappers;

import backend.academy.linktracker.scrapper.dto.responses.StackOverflowAnswerResponse;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StackOverflowAnswerWrapper {
    private List<StackOverflowAnswerResponse> items;
}
