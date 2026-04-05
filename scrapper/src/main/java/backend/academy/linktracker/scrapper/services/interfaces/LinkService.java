package backend.academy.linktracker.scrapper.services.interfaces;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.entity.Link;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LinkService {
    ListLink getLinks(Long chatId, String tag);

    AddLink addLink(Long chatId, AddLink request);

    void removeLink(Long chatId, RemoveLink request);

    List<Link> getAllLinks();

    void updateLastUpdated(Long linkId, LocalDateTime lastUpdated);

    Page<Link> getLinksPage(Long chatId, Pageable pageable);

    Page<Link> getAllLinksWithPagination(Pageable pageable);

    ListLink getLinks(Long chatId, String tag, int page, int size);
}
