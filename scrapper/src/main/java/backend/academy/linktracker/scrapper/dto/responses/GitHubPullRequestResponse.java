package backend.academy.linktracker.scrapper.dto.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GitHubPullRequestResponse {
    private Long id;
    private String title;
    private String body;

    @JsonProperty("user")
    private GitHubUser user;

    @JsonProperty("created_at")
    private String createdAt;

    @JsonProperty("updated_at")
    private String updatedAt;

    @Getter
    @Setter
    public static class GitHubUser {
        private String login;
    }
}
