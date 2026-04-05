package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.dto.StackOverflowResponse;
import backend.academy.linktracker.scrapper.dto.responses.StackOverflowAnswerResponse;
import backend.academy.linktracker.scrapper.dto.responses.StackOverflowCommentResponse;
import java.util.List;
import java.util.Optional;

public interface StackOverflowClient {
    Optional<StackOverflowResponse> fetchQuestion(Long id);

    Optional<List<StackOverflowAnswerResponse>> fetchAnswers(Long id);

    Optional<List<StackOverflowCommentResponse>> fetchComments(Long id);
}
