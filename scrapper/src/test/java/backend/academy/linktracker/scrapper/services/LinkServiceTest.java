package backend.academy.linktracker.scrapper.services;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.LinkResponse;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LinkServiceTest {

    @Mock
    private LinkRepository linkRepository;

    @InjectMocks
    private LinkService linkService;

    private final Long CHAT_ID = 12345L;
    private final String URL = "https://github.com/test";
    private final List<String> TAGS = List.of("tag1", "tag2");

    @Test
    void getLinks_WithoutTag_ShouldReturnAllLinks() {
        Link link1 = new Link(URL, TAGS, CHAT_ID);
        link1.setId(1L);
        link1.setLastUpdated(LocalDateTime.now());

        Link link2 = new Link("https://github.com/test2", List.of("other"), CHAT_ID);
        link2.setId(2L);
        link2.setLastUpdated(LocalDateTime.now());

        when(linkRepository.findByChatId(CHAT_ID)).thenReturn(List.of(link1, link2));

        ListLink result = linkService.getLinks(CHAT_ID, null);

        assertEquals(2, result.getResponse().size());
        verify(linkRepository).findByChatId(CHAT_ID);
    }

    @Test
    void getLinks_WithTag_ShouldFilterByTag() {
        Link link1 = new Link(URL, TAGS, CHAT_ID);
        link1.setId(1L);
        link1.setLastUpdated(LocalDateTime.now());

        Link link2 = new Link("https://github.com/test2", List.of("other"), CHAT_ID);
        link2.setId(2L);
        link2.setLastUpdated(LocalDateTime.now());

        when(linkRepository.findByChatId(CHAT_ID)).thenReturn(List.of(link1, link2));

        ListLink result = linkService.getLinks(CHAT_ID, "tag1");

        assertEquals(1, result.getResponse().size());
        assertEquals(URL, result.getResponse().get(0).getUrl());
    }

    @Test
    void addLink_WhenLinkNotExists_ShouldSaveAndReturn() {
        AddLink request = new AddLink(URL, TAGS);

        when(linkRepository.existByUrlAndChatId(URL, CHAT_ID)).thenReturn(false);

        Link savedLink = new Link(URL, TAGS, CHAT_ID);
        savedLink.setId(1L);
        when(linkRepository.save(any(Link.class))).thenReturn(savedLink);

        AddLink result = linkService.addLink(CHAT_ID, request);

        assertEquals(URL, result.getLink());
        assertEquals(TAGS, result.getTags());
        verify(linkRepository).save(any(Link.class));
    }

    @Test
    void addLink_WhenLinkExists_ShouldThrowException() {
        AddLink request = new AddLink(URL, TAGS);

        when(linkRepository.existByUrlAndChatId(URL, CHAT_ID)).thenReturn(true);

        assertThrows(RuntimeException.class, () -> linkService.addLink(CHAT_ID, request));
        verify(linkRepository, never()).save(any(Link.class));
    }

    @Test
    void removeLink_ShouldCallRepository() {
        RemoveLink request = new RemoveLink(URL);

        linkService.removeLink(CHAT_ID, request);

        verify(linkRepository).remove(CHAT_ID, URL);
    }

    @Test
    void getAllLinks_ShouldReturnAllLinks() {
        List<Link> expected = List.of(new Link(URL, TAGS, CHAT_ID));
        when(linkRepository.findAll()).thenReturn(expected);

        List<Link> result = linkService.getAllLinks();

        assertEquals(expected, result);
    }

    @Test
    void updateLastUpdated_ShouldCallRepository() {
        Long linkId = 1L;
        LocalDateTime time = LocalDateTime.now();

        linkService.updateLastUpdated(linkId, time);

        verify(linkRepository).updateLastUpdated(linkId, time);
    }
}
