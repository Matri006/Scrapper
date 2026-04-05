package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.dto.UpdateDetails;
import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.Tag;
import backend.academy.linktracker.scrapper.formatter.UpdateMessageFormatter;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import backend.academy.linktracker.scrapper.services.interfaces.MessageSender;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LinkShedulerTest {

    @Mock
    private LinkService linkService;

    @Mock
    private LinkUpdateService updateService;

    @Mock
    private MessageSender messageSender;

    @Mock
    private UpdateMessageFormatter messageFormatter;

    @InjectMocks
    private LinkSheduler linkSheduler;

    private Chat testChat;
    private Link testLink;

    @BeforeEach
    void setUp() throws IllegalAccessException, NoSuchFieldException {
        testChat = new Chat(12345L);
        testLink = new Link("https://github.com/test", testChat);
        testLink.setId(1L);
        testLink.setLastUpdated(LocalDateTime.now().minusDays(1));

        Tag tag = new Tag("tag", testLink);
        testLink.setTags(List.of(tag));

        Field batchSizeField = LinkSheduler.class.getDeclaredField("batchSize");
        batchSizeField.setAccessible(true);
        batchSizeField.setInt(linkSheduler, 10);

        Field threadsCountField = LinkSheduler.class.getDeclaredField("threadsCount");
        threadsCountField.setAccessible(true);
        threadsCountField.setInt(linkSheduler, 1);
    }

    @Test
    void updateLinks_WhenNoLinks_ShouldDoNothing() {
        //Arrange
        Page<Link> emptyPage = new PageImpl<>(List.of());
        when(linkService.getAllLinksWithPagination(any(Pageable.class)))
            .thenReturn(emptyPage);

        //Act
        linkSheduler.updateLinks();

        //Assert
        verifyNoInteractions(updateService, messageSender);
    }

    @Test
    void updateLinks_WhenLinkHasUpdate_ShouldSendNotification() {
        //Arrange
        Page<Link> page = new PageImpl<>(List.of(testLink));
        UpdateDetails details = mock(UpdateDetails.class);
        when(details.getCreatedAt()).thenReturn(LocalDateTime.now());
        when(details.getChatId()).thenReturn(12345L);
        when(linkService.getAllLinksWithPagination(any(Pageable.class)))
            .thenReturn(page);
        when(updateService.checkForUpdatesWithDetails(testLink))
            .thenReturn(Optional.of(details));

        //Act
        linkSheduler.updateLinks();

        //Assert
        verify(linkService).updateLastUpdated(eq(testLink.getId()), any());
        verify(messageSender).send(any(LinkUpdate.class));
    }

    @Test
    void updateLinks_WhenLinkHasNoUpdate_ShouldNotSendNotification() {
        //Arrange
        Page<Link> page = new PageImpl<>(List.of(testLink));
        when(linkService.getAllLinksWithPagination(any(Pageable.class)))
            .thenReturn(page);
        when(updateService.checkForUpdatesWithDetails(testLink))
            .thenReturn(Optional.empty());

        //Act
        linkSheduler.updateLinks();

        //Assert
        verify(linkService, never()).updateLastUpdated(any(), any());
        verify(messageSender, never()).send(any());
    }

    @Test
    void updateLinks_WhenExceptionOccurs_ShouldContinueWithNextLink() {
        //Arrange
        Link link1 = testLink;
        Link link2 = new Link("https://github.com/test2", testChat);
        link2.setId(2L);
        link2.setLastUpdated(LocalDateTime.now().minusDays(1));
        link2.setTags(List.of(new Tag("tag", link2)));
        Page<Link> page = new PageImpl<>(List.of(link1, link2));
        when(linkService.getAllLinksWithPagination(any(Pageable.class)))
            .thenReturn(page);
        UpdateDetails details = mock(UpdateDetails.class);
        when(details.getCreatedAt()).thenReturn(LocalDateTime.now());
        when(details.getChatId()).thenReturn(12345L);
        when(updateService.checkForUpdatesWithDetails(link1))
            .thenThrow(new RuntimeException("Error"));
        when(updateService.checkForUpdatesWithDetails(link2))
            .thenReturn(Optional.of(details));


        //Act
        linkSheduler.updateLinks();


        //Assert
        verify(messageSender, times(2)).send(any(LinkUpdate.class));
        verify(linkService, times(1)).updateLastUpdated(eq(link2.getId()), any());
    }

    @Test
    void updateLinks_WhenLinkFails_ShouldSendFailedLinksMessage() {
        //Arrange
        Link link = testLink;
        Page<Link> page = new PageImpl<>(List.of(link));
        when(linkService.getAllLinksWithPagination(any(Pageable.class)))
            .thenReturn(page);
        when(updateService.checkForUpdatesWithDetails(link))
            .thenThrow(new RuntimeException("fail"));

        //Act
        linkSheduler.updateLinks();

        //Assert
        verify(messageSender).send(argThat(update ->
            update.getDescription().contains("Не удалось обработать ссылки") &&
                update.getDescription().contains(link.getUrl()) &&
                update.getChatId().equals(link.getChat().getId())
        ));
    }

    @Test
    void updateLinks_WhenMultipleFailures_ShouldAggregateFailedLinks() {
        //Arrange
        Link link1 = testLink;
        Link link2 = new Link("https://github.com/test2", testChat);
        link2.setId(2L);
        link2.setLastUpdated(LocalDateTime.now().minusDays(1));
        link2.setTags(List.of(new Tag("tag", link2)));
        Page<Link> page = new PageImpl<>(List.of(link1, link2));
        when(linkService.getAllLinksWithPagination(any(Pageable.class)))
            .thenReturn(page);
        when(updateService.checkForUpdatesWithDetails(any()))
            .thenThrow(new RuntimeException("error"));

        //Act
        linkSheduler.updateLinks();

        //Assert
        verify(messageSender, atLeastOnce()).send(argThat(update ->
            update.getDescription().contains("Не удалось обработать ссылки") &&
                update.getDescription().contains(link1.getUrl()) &&
                update.getDescription().contains(link2.getUrl())
        ));
    }

    @Test
    void updateLinks_ShouldProcessInBatches() {
        //Arrange
        Link link1 = testLink;
        Link link2 = new Link("https://github.com/test2", testChat);
        link2.setId(2L);
        link2.setLastUpdated(LocalDateTime.now().minusDays(1));
        Link link3 = new Link("https://github.com/test3", testChat);
        link3.setId(3L);
        link3.setLastUpdated(LocalDateTime.now().minusDays(1));
        Page<Link> page = new PageImpl<>(List.of(link1, link2, link3));
        when(linkService.getAllLinksWithPagination(any(Pageable.class)))
            .thenReturn(page);
        UpdateDetails details = mock(UpdateDetails.class);
        when(details.getCreatedAt()).thenReturn(LocalDateTime.now());
        when(details.getChatId()).thenReturn(12345L);
        when(updateService.checkForUpdatesWithDetails(any()))
            .thenReturn(Optional.of(details));

        //Act
        linkSheduler.updateLinks();

        //Assert
        verify(messageSender, times(3)).send(any(LinkUpdate.class));
    }

    @Test
    void updateLinks_WhenMultipleThreads_ShouldStillProcessAllLinks() {
        //Arrange
        Link link1 = testLink;
        Link link2 = new Link("https://github.com/test2", testChat);
        link2.setId(2L);
        link2.setLastUpdated(LocalDateTime.now().minusDays(1));
        Page<Link> page = new PageImpl<>(List.of(link1, link2));
        when(linkService.getAllLinksWithPagination(any(Pageable.class)))
            .thenReturn(page);
        UpdateDetails details = mock(UpdateDetails.class);
        when(details.getCreatedAt()).thenReturn(LocalDateTime.now());
        when(details.getChatId()).thenReturn(12345L);
        when(updateService.checkForUpdatesWithDetails(link1))
            .thenReturn(Optional.of(details));
        when(updateService.checkForUpdatesWithDetails(link2))
            .thenReturn(Optional.of(details));

        //Act
        linkSheduler.updateLinks();

        //Assert
        verify(messageSender, times(2)).send(any(LinkUpdate.class));
        verify(linkService, times(2)).updateLastUpdated(any(), any());
    }

    @Test
    void updateLinks_WhenNoUpdates_ShouldNotSendAnything() {
        //Arrange
        Page<Link> page = new PageImpl<>(List.of(testLink));
        when(linkService.getAllLinksWithPagination(any(Pageable.class)))
            .thenReturn(page);
        when(updateService.checkForUpdatesWithDetails(testLink))
            .thenReturn(Optional.empty());

        //Act
        linkSheduler.updateLinks();

        //Assert
        verifyNoInteractions(messageSender);
    }

    @Test
    void updateLinks_ShouldSendCorrectLinkUpdate() {
        //Arrange
        Page<Link> page = new PageImpl<>(List.of(testLink));
        when(linkService.getAllLinksWithPagination(any(Pageable.class)))
            .thenReturn(page);
        UpdateDetails details = mock(UpdateDetails.class);
        when(details.getCreatedAt()).thenReturn(LocalDateTime.now());
        when(details.getChatId()).thenReturn(12345L);
        when(updateService.checkForUpdatesWithDetails(testLink))
            .thenReturn(Optional.of(details));
        when(messageFormatter.format(details)).thenReturn("formatted");

        //Act
        linkSheduler.updateLinks();

        //Assert
        verify(messageSender).send(argThat(update ->
            update.getDescription().equals("formatted") &&
                update.getUrl().equals(testLink.getUrl()) &&
                update.getChatId().equals(testChat.getId())
        ));
    }
}
