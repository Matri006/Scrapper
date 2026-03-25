package backend.academy.linktracker.scrapper.services;

import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.clients.BotClient;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.entity.Link;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkShedulerTest {

    @Mock
    private LinkService linkService;

    @Mock
    private LinkUpdateService updateService;

    @Mock
    private BotClient botClient;

    @InjectMocks
    private LinkSheduler linkSheduler;

    @Test
    void updateLinks_WhenNoLinks_ShouldDoNothing() {
        when(linkService.getAllLinks()).thenReturn(List.of());

        linkSheduler.updateLinks();

        verifyNoInteractions(updateService, botClient);
    }

    @Test
    void updateLinks_WhenLinkHasUpdate_ShouldSendNotification() {
        Link link = new Link("https://github.com/test", List.of("tag"), 12345L);
        link.setId(1L);
        link.setLastUpdated(LocalDateTime.now().minusDays(1));

        LocalDateTime newDate = LocalDateTime.now();

        when(linkService.getAllLinks()).thenReturn(List.of(link));
        when(updateService.checkForUpdates(link)).thenReturn(Optional.of(newDate));

        linkSheduler.updateLinks();

        verify(linkService).updateLastUpdated(link.getId(), newDate);
        verify(botClient).sendUpdate(any(LinkUpdate.class));
    }

    @Test
    void updateLinks_WhenLinkHasNoUpdate_ShouldNotSendNotification() {
        Link link = new Link("https://github.com/test", List.of("tag"), 12345L);

        when(linkService.getAllLinks()).thenReturn(List.of(link));
        when(updateService.checkForUpdates(link)).thenReturn(Optional.empty());

        linkSheduler.updateLinks();

        verify(linkService, never()).updateLastUpdated(any(), any());
        verify(botClient, never()).sendUpdate(any());
    }

    @Test
    void updateLinks_WhenExceptionOccurs_ShouldContinueWithNextLink() {
        Link link1 = new Link("https://github.com/test1", List.of("tag"), 12345L);
        Link link2 = new Link("https://github.com/test2", List.of("tag"), 12345L);
        LocalDateTime newDate = LocalDateTime.now();

        when(linkService.getAllLinks()).thenReturn(List.of(link1, link2));
        when(updateService.checkForUpdates(link1)).thenThrow(new RuntimeException("Error"));
        when(updateService.checkForUpdates(link2)).thenReturn(Optional.of(newDate));

        linkSheduler.updateLinks();

        verify(linkService).updateLastUpdated(link2.getId(), newDate);
        verify(botClient, times(1)).sendUpdate(any());
    }
}
