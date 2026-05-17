package backend.academy.linktracker.scrapper.dto.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StackOverflowCommentResponse {
    @JsonProperty("owner")
    private StackOverFlowOwnerResponse owner;

    @JsonProperty("body")
    private String body;

    @JsonProperty("creation_date")
    private long creationDate;
}
