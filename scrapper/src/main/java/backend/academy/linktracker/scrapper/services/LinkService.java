package backend.academy.linktracker.scrapper.services;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.LinkResponse;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinkService {
    private final LinkRepository linkRepository;

    public ListLink getLinks(Long chatId, String tag) {
        List<Link> userLinks = linkRepository.findByChatId(chatId);
        if (tag != null && !tag.isEmpty()) {
            userLinks = userLinks.stream()
                .filter(link -> link.getTags() != null && link.getTags().contains(tag))
                .toList();
        }
        List<LinkResponse> responses = userLinks.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
        return new ListLink(chatId, responses);
    }

    public AddLink addLink(Long chatId, AddLink request) {
        if (linkRepository.existByUrlAndChatId(request.getLink(), chatId)) {
            throw new RuntimeException("Link already exists");
        }
        Link link = new Link(request.getLink(), request.getTags(), chatId);
        link = linkRepository.save(link);
        return new AddLink(link.getUrl(), link.getTags());
    }

    public void removeLink(Long chatId, RemoveLink request) {
        linkRepository.remove(chatId, request.getLink());
        log.atInfo()
            .setMessage("Ссылка удалена")
            .addKeyValue("chatId", chatId)
            .addKeyValue("URl", request.getLink()).log();
    }
    private LinkResponse toResponse(Link link) {
        return new LinkResponse(
            link.getId(),
            link.getUrl(),
            link.getTags(),
            link.getLastUpdated()
        );
    }

    public List<Link> getAllLinks() {
        return linkRepository.findAll();
    }

    public void updateLastUpdated(Long linkId, java.time.LocalDateTime lastUpdated) {
        linkRepository.updateLastUpdated(linkId, lastUpdated);
    }
}
