package backend.academy.linktracker.scrapper.services.orm;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.LinkResponse;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.Tag;
import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(name = "app.access-type", havingValue = "ORM")
public class OrmLinkService implements LinkService {
    private final LinkRepository linkRepository;
    private final ChatRepository chatRepository;

    public OrmLinkService(
            @Qualifier("OrmLinkRepository") LinkRepository linkRepository,
            @Qualifier("OrmChatRepository") ChatRepository chatRepository) {
        this.linkRepository = linkRepository;
        this.chatRepository = chatRepository;
    }

    @Override
    public ListLink getLinks(Long chatId, String tag) {
        Page<Link> pageResult = linkRepository.findByChatId(chatId, Pageable.unpaged());
        List<Link> userLinks = pageResult.getContent();

        if (tag != null && !tag.isEmpty()) {
            userLinks = userLinks.stream()
                    .filter(link -> link.getTags() != null
                            && link.getTags().stream().anyMatch(t -> t.getTag().equals(tag)))
                    .toList();
        }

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

        if (request.getTags() != null) {

            Link finalLink = link;

            List<Tag> tags = request.getTags().stream()
                    .map(tag -> new Tag(tag, finalLink))
                    .toList();

            link.setTags(tags);
        }

        link = linkRepository.save(link);

        return new AddLink(link.getUrl(), request.getTags());
    }

    @Override
    @Transactional
    public void removeLink(Long chatId, RemoveLink request) {
        linkRepository.remove(chatId, request.getLink());

        log.atInfo()
                .setMessage("Ссылка удалена")
                .addKeyValue("chatId", chatId)
                .addKeyValue("url", request.getLink())
                .log();
    }

    private LinkResponse toResponse(Link link) {
        Hibernate.initialize(link.getTags());
        List<String> tags = link.getTags() == null
                ? List.of()
                : link.getTags().stream().map(Tag::getTag).toList();

        return new LinkResponse(link.getId(), link.getUrl(), tags, link.getLastUpdated());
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
        Pageable pageable = PageRequest.of(page, size);
        Page<Link> pageResult = linkRepository.findByChatId(chatId, pageable);
        List<Link> filteredLinks = pageResult.getContent();
        if (tag != null && !tag.isEmpty()) {
            filteredLinks = filteredLinks.stream()
                    .filter(link -> link.getTags() != null
                            && link.getTags().stream().anyMatch(t -> t.getTag().equals(tag)))
                    .toList();
        }
        List<LinkResponse> responses =
                filteredLinks.stream().map(this::toResponse).toList();
        ListLink result = new ListLink(chatId, responses);
        result.setTotalElements(pageResult.getTotalElements());
        result.setTotalPages(pageResult.getTotalPages());
        result.setCurrentPage(pageResult.getNumber());
        result.setPageSize(pageResult.getSize());
        result.setHasNext(pageResult.hasNext());
        result.setHasPrevious(pageResult.hasPrevious());
        return result;
    }
}
