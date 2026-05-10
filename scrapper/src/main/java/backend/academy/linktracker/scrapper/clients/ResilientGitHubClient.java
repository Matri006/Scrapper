package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.clients.impl.MyGitHubClient;
import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import backend.academy.linktracker.scrapper.dto.responses.GitHubIssueResponse;
import backend.academy.linktracker.scrapper.dto.responses.GitHubPullRequestResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class ResilientGitHubClient implements GitHabClient {

    private final MyGitHubClient proxy;
    private final Retry retry;
    private final CircuitBreaker circuitBreaker;

    public ResilientGitHubClient(MyGitHubClient proxy,
                                 @Qualifier("gitHubRetry") Retry retry,
                                 @Qualifier("gitHubCircuitBreaker") CircuitBreaker circuitBreaker) {
        this.proxy = proxy;
        this.retry = retry;
        this.circuitBreaker = circuitBreaker;
    }

    @Override
    public Optional<GitHubResponse> fetchRepository(String owner, String repo) {
        Supplier<Optional<GitHubResponse>> decorated = Retry.decorateSupplier(retry,
            CircuitBreaker.decorateSupplier(circuitBreaker,
                () -> proxy.fetchRepository(owner, repo)));
        return decorated.get();
    }

    @Override
    public Optional<List<GitHubIssueResponse>> fetchIssues(String owner, String repo) {
        Supplier<Optional<List<GitHubIssueResponse>>> decorated = Retry.decorateSupplier(retry,
            CircuitBreaker.decorateSupplier(circuitBreaker,
                () -> proxy.fetchIssues(owner, repo)));
        return decorated.get();
    }

    @Override
    public Optional<List<GitHubPullRequestResponse>> fetchPullRequests(String owner, String repo) {
        Supplier<Optional<List<GitHubPullRequestResponse>>> decorated = Retry.decorateSupplier(retry,
            CircuitBreaker.decorateSupplier(circuitBreaker,
                () -> proxy.fetchPullRequests(owner, repo)));
        return decorated.get();
    }
}
