package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.clients.GitHabClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.dto.Item;
import backend.academy.linktracker.scrapper.dto.StackOverflowResponse;
import backend.academy.linktracker.scrapper.dto.UpdateDetails;
import backend.academy.linktracker.scrapper.dto.responses.StackOverflowAnswerResponse;
import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LinkUpdateServiceTest {

    @Mock
    private GitHabClient gitHabClient;

    @Mock
    private StackOverflowClient stackOverflowClient;

    @InjectMocks
    private LinkUpdateService updateService;

    private Chat chat;

    @BeforeEach
    void setUp() {
        chat = new Chat(123L);
    }

    @Test
    void shouldReturnUpdateDetailsForStackOverflow() {
        //Arrange
        Link link = new Link("https://stackoverflow.com/questions/12345", chat);
        LocalDateTime lastUpdate = LocalDateTime.now().minusHours(1);
        link.setLastUpdated(lastUpdate);
        long newer = lastUpdate
            .plusHours(2)
            .atZone(java.time.ZoneId.systemDefault())
            .toEpochSecond();
        StackOverflowAnswerResponse answer = new StackOverflowAnswerResponse();
        answer.setCreationDate(newer);
        answer.setBody("New answer");
        answer.setOwner("user");
        when(stackOverflowClient.fetchAnswers(12345L))
            .thenReturn(Optional.of(List.of(answer)));

        //Act
        Optional<UpdateDetails> result = updateService.checkForUpdatesWithDetails(link);

        //Assert
        assertTrue(result.isPresent());
        verify(stackOverflowClient).fetchAnswers(12345L);
    }

    @Test
    void shouldReturnEmptyIfNoUpdate() {
        //Arrange
        Link link = new Link("https://stackoverflow.com/questions/12345", chat);
        LocalDateTime now = LocalDateTime.now();
        link.setLastUpdated(now);
        long same = now
            .atZone(java.time.ZoneId.systemDefault())
            .toEpochSecond();
        Item item = new Item();
        item.setQuestionId(12345L);
        item.setTitle("Old");
        item.setLastActivityDate(same);
        StackOverflowResponse response = new StackOverflowResponse();
        response.setItems(List.of(item));
        lenient().when(stackOverflowClient.fetchQuestion(12345L))
            .thenReturn(Optional.of(response));

        //Act
        Optional<UpdateDetails> result = updateService.checkForUpdatesWithDetails(link);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldIgnoreUnsupportedLinks() {
        //Arrange
        Link link = new Link("https://example.com", chat);

        //Act
        Optional<UpdateDetails> result = updateService.checkForUpdatesWithDetails(link);

        //Assert
        assertTrue(result.isEmpty());
        verifyNoInteractions(gitHabClient, stackOverflowClient);
    }
}
