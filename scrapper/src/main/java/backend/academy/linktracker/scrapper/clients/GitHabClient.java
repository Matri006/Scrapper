package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import backend.academy.linktracker.scrapper.dto.responses.GitHubIssueResponse;
import backend.academy.linktracker.scrapper.dto.responses.GitHubPullRequestResponse;
import java.util.List;
import java.util.Optional;

public interface GitHabClient {
    Optional<GitHubResponse> fetchRepository(String owner, String repo);

    Optional<List<GitHubIssueResponse>> fetchIssues(String owner, String repo);

    Optional<List<GitHubPullRequestResponse>> fetchPullRequests(String owner, String repo);
}
