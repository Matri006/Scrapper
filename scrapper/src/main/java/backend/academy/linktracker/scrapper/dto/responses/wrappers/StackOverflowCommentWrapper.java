package backend.academy.linktracker.scrapper.dto.responses.wrappers;

import backend.academy.linktracker.scrapper.dto.responses.StackOverflowCommentResponse;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class StackOverflowCommentWrapper {
    private List<StackOverflowCommentResponse> items;
}
