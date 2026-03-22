package backend.academy.linktracker.scrapper.services.interfaces;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import backend.academy.linktracker.scrapper.entity.Link;
import java.time.LocalDateTime;
import java.util.List;

public interface LinkService {
    ListLink getLinks(Long chatId, String tag);

    AddLink addLink(Long chatId, AddLink request);

    void removeLink(Long chatId, RemoveLink request);

    List<Link> getAllLinks();

    void updateLastUpdated(Long linkId, LocalDateTime lastUpdated);
}
