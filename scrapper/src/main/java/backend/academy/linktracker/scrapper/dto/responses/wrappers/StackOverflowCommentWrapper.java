package backend.academy.linktracker.scrapper.dto.responses.wrappers;

import backend.academy.linktracker.scrapper.dto.responses.StackOverflowCommentResponse;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StackOverflowCommentWrapper {
    private List<StackOverflowCommentResponse> items;
}
