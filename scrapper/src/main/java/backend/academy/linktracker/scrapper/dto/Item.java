package backend.academy.linktracker.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Item {
    @JsonProperty("last_activity_date")
    private Long lastActivityDate;

    @JsonProperty("last_edit_date")
    private Long lastEditDate;

    private String title;

    @JsonProperty("question_id")
    private Long questionId;
}
