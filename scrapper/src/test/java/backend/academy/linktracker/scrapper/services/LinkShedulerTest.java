package backend.academy.linktracker.scrapper.services;

import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.clients.BotClient;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import backend.academy.linktracker.scrapper.entity.Tag;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import org.junit.jupiter.api.BeforeEach;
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

    private Chat testChat;
    private Link testLink;

    @BeforeEach
    void setUp() {
        testChat = new Chat(12345L);
        testLink = new Link("https://github.com/test", testChat);
        testLink.setId(1L);
        testLink.setLastUpdated(LocalDateTime.now().minusDays(1));

        Tag tag = new Tag("tag", testLink);
        testLink.setTags(List.of(tag));
    }

    @Test
    void updateLinks_WhenNoLinks_ShouldDoNothing() {
        when(linkService.getAllLinks()).thenReturn(List.of());

        linkSheduler.updateLinks();

        verifyNoInteractions(updateService, botClient);
    }

    @Test
    void updateLinks_WhenLinkHasUpdate_ShouldSendNotification() {
        LocalDateTime newDate = LocalDateTime.now();

        when(linkService.getAllLinks()).thenReturn(List.of(testLink));
        when(updateService.checkForUpdates(testLink)).thenReturn(Optional.of(newDate));

        linkSheduler.updateLinks();

        verify(linkService).updateLastUpdated(testLink.getId(), newDate);
        verify(botClient).sendUpdate(any(LinkUpdate.class));
    }

    @Test
    void updateLinks_WhenLinkHasNoUpdate_ShouldNotSendNotification() {
        when(linkService.getAllLinks()).thenReturn(List.of(testLink));
        when(updateService.checkForUpdates(testLink)).thenReturn(Optional.empty());

        linkSheduler.updateLinks();

        verify(linkService, never()).updateLastUpdated(any(), any());
        verify(botClient, never()).sendUpdate(any());
    }

    @Test
    void updateLinks_WhenExceptionOccurs_ShouldContinueWithNextLink() {
        Link link1 = testLink;
        Link link2 = new Link("https://github.com/test2", testChat);
        link2.setId(2L);
        link2.setLastUpdated(LocalDateTime.now().minusDays(1));
        link2.setTags(List.of(new Tag("tag", link2)));

        LocalDateTime newDate = LocalDateTime.now();

        when(linkService.getAllLinks()).thenReturn(List.of(link1, link2));
        when(updateService.checkForUpdates(link1)).thenThrow(new RuntimeException("Error"));
        when(updateService.checkForUpdates(link2)).thenReturn(Optional.of(newDate));

        linkSheduler.updateLinks();

        verify(linkService).updateLastUpdated(link2.getId(), newDate);
        verify(botClient, times(1)).sendUpdate(any());
    }
}
