package backend.academy.linktracker.scrapper.services.sql;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.LinkResponse;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.Tag;
import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.TagRepository;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
public class SQLLinkService implements LinkService {
    private final LinkRepository linkRepository;
    private final ChatRepository chatRepository;
    private final TagRepository tagRepository;

    public SQLLinkService(
            @Qualifier("SQLinkRepository") LinkRepository linkRepository,
            @Qualifier("SQLChatRepository") ChatRepository chatRepository,
            @Qualifier("SQLTagRepository") TagRepository tagRepository) {
        this.linkRepository = linkRepository;
        this.chatRepository = chatRepository;
        this.tagRepository = tagRepository;
    }

    @Override
    public ListLink getLinks(Long chatId, String tag) {
        Page<Link> pageResult = linkRepository.findByChatId(chatId, Pageable.unpaged());
        List<Link> userLinks = pageResult.getContent();
        List<LinkResponse> responses = userLinks.stream().map(this::toResponse).toList();
        return new ListLink(chatId, responses);
    }

    @Override
    @Transactional
    public AddLink addLink(Long chatId, AddLink request) {
        if (linkRepository.existByUrlAndChatId(request.getLink(), chatId)) {
            throw new RuntimeException("Ссылка уже существует");
        }
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Чат не найден"));
        Link link = new Link(request.getLink(), chat);
        link = linkRepository.save(link);
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            for (String tagName : request.getTags()) {
                Tag tag = new Tag(tagName, link);
                tagRepository.save(tag);
            }
        }
        return new AddLink(link.getUrl(), request.getTags());
    }

    @Override
    @Transactional
    public void removeLink(Long chatId, RemoveLink request) {
        Link linkToRemove = null;
        Page<Link> pageResult = linkRepository.findByChatId(chatId, Pageable.unpaged());
        List<Link> userLinks = pageResult.getContent();
        for (Link link : userLinks) {
            if (link.getUrl().equals(request.getLink())) {
                linkToRemove = link;
                break;
            }
        }
        if (linkToRemove == null) {
            throw new RuntimeException("Ссылка не найдена");
        }
        tagRepository.deleteByLinkId(linkToRemove.getId());
        linkRepository.remove(chatId, request.getLink());
        log.atInfo()
                .setMessage("Ссылка удалена")
                .addKeyValue("chatId", chatId)
                .addKeyValue("url", request.getLink())
                .log();
    }

    @Override
    public List<Link> getAllLinks() {
        return linkRepository.findAll();
    }

    @Override
    public void updateLastUpdated(Long linkId, LocalDateTime lastUpdated) {
        linkRepository.updateLastUpdated(linkId, lastUpdated);
    }

    @Override
    public Page<Link> getLinksPage(Long chatId, Pageable pageable) {
        return linkRepository.findByChatId(chatId, pageable);
    }

    @Override
    public Page<Link> getAllLinksWithPagination(Pageable pageable) {
        return linkRepository.findAll(pageable);
    }

    @Override
    public ListLink getLinks(Long chatId, String tag, int page, int size) {
        return null;
    }

    private LinkResponse toResponse(Link link) {
        List<Tag> tags = tagRepository.findByLinkId(link.getId());
        List<String> tagNames =
                tags == null ? List.of() : tags.stream().map(Tag::getTag).toList();
        return new LinkResponse(link.getId(), link.getUrl(), tagNames, link.getLastUpdated());
    }
}
