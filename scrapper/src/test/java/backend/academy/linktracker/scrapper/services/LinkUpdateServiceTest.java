package backend.academy.linktracker.scrapper.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.clients.GitHabClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import backend.academy.linktracker.scrapper.dto.Item;
import backend.academy.linktracker.scrapper.dto.StackOverflowResponse;
import backend.academy.linktracker.scrapper.entity.Link;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateServiceTest {

    @Mock
    private GitHabClient gitHabClient;

    @Mock
    private StackOverflowClient stackOverflowClient;

    @InjectMocks
    private LinkUpdateService updateService;

    @Test
    void checkForUpdates_WithGitHubLink_ShouldCheckGitHub() {
        String url = "https://github.com/owner/repo";
        Link link = new Link(url, List.of(), 12345L);
        link.setLastUpdated(LocalDateTime.now().minusDays(1));

        GitHubResponse response = new GitHubResponse();
        response.setUpdatedAt(LocalDateTime.now().toString());

        when(gitHabClient.fetchRepository("owner", "repo")).thenReturn(Optional.of(response));

        Optional<LocalDateTime> result = updateService.checkForUpdates(link);

        assertTrue(result.isPresent());
    }

    @Test
    void checkForUpdates_WithGitHubLinkAndNoUpdate_ShouldReturnEmpty() {
        String url = "https://github.com/owner/repo";
        LocalDateTime lastUpdate = LocalDateTime.now();
        Link link = new Link(url, List.of(), 12345L);
        link.setLastUpdated(lastUpdate);

        GitHubResponse response = new GitHubResponse();
        response.setUpdatedAt(lastUpdate.toString());

        when(gitHabClient.fetchRepository("owner", "repo")).thenReturn(Optional.of(response));

        Optional<LocalDateTime> result = updateService.checkForUpdates(link);

        assertTrue(result.isEmpty());
    }

    @Test
    void checkForUpdates_WithStackOverflowLink_ShouldCheckStackOverflow() {
        String url = "https://stackoverflow.com/questions/12345";
        Link link = new Link(url, List.of(), 12345L);
        link.setLastUpdated(LocalDateTime.now().minusDays(1));

        Item item = new Item();
        item.setLastActivityDate(System.currentTimeMillis() / 1000);

        StackOverflowResponse response = new StackOverflowResponse();
        response.setItems(List.of(item));

        when(stackOverflowClient.fetchQuestion(12345L)).thenReturn(Optional.of(response));

        Optional<LocalDateTime> result = updateService.checkForUpdates(link);

        assertTrue(result.isPresent());
    }

    @Test
    void checkForUpdates_WithUnsupportedLink_ShouldReturnEmpty() {
        String url = "https://example.com";
        Link link = new Link(url, List.of(), 12345L);

        Optional<LocalDateTime> result = updateService.checkForUpdates(link);

        assertTrue(result.isEmpty());
        verifyNoInteractions(gitHabClient, stackOverflowClient);
    }

    @Test
    void checkForUpdates_WithInvalidGitHubUrl_ShouldReturnEmpty() {
        String url = "https://github.com/onlyowner";
        Link link = new Link(url, List.of(), 12345L);

        Optional<LocalDateTime> result = updateService.checkForUpdates(link);

        assertTrue(result.isEmpty());
        verifyNoInteractions(gitHabClient);
    }

    @Test
    void checkForUpdates_WithInvalidStackOverflowUrl_ShouldReturnEmpty() {
        String url = "https://stackoverflow.com/questions/";
        Link link = new Link(url, List.of(), 12345L);

        Optional<LocalDateTime> result = updateService.checkForUpdates(link);

        assertTrue(result.isEmpty());
        verifyNoInteractions(stackOverflowClient);
    }
}
