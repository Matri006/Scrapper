package backend.academy.linktracker.scrapper.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GitHubResponse {
    private String updatedAt;
    private String name;
    private String description;
}
