package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import java.util.Optional;

public interface GitHabClient {
    Optional<GitHubResponse> fetchRepository(String owner, String repo);
}
