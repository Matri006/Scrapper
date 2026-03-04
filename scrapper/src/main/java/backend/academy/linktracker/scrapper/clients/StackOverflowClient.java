package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.dto.StackOverflowResponse;
import java.util.Optional;

public interface StackOverflowClient {
    Optional<StackOverflowResponse> fetchQuestion(Long id);
}
