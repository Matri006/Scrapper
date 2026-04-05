package backend.academy.linktracker.scrapper.repositories;

import backend.academy.linktracker.scrapper.entity.Link;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LinkRepository {

    Link save(Link link);

    Page<Link> findByChatId(Long chatId);

    boolean existByUrlAndChatId(String url, Long chatId);

    void remove(Long chatId, String url);

    List<Link> findAll();

    void updateLastUpdated(Long id, LocalDateTime lastUpdated);

    Page<Link> findAll(Pageable pageable);

    Page<Link> findByChatId(Long chatId, Pageable pageable);
}
