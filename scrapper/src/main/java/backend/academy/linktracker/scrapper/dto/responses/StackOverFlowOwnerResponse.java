package backend.academy.linktracker.scrapper.dto.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StackOverFlowOwnerResponse {
    @JsonProperty("display_name")
    private String displayName;
}
