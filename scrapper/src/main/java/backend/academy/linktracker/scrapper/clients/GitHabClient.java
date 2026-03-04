package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.Optional;


public interface GitHabClient {
    Optional<GitHubResponse> fetchRepository(String owner, String repo);


}
