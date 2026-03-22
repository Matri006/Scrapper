package backend.academy.linktracker.scrapper.repositories;

import backend.academy.linktracker.scrapper.entity.Link;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

public interface LinkRepository {

    Link save(Link link);

    List<Link> findByChatId(Long chatId);

    boolean existByUrlAndChatId(String url, Long chatId);

    void remove(Long chatId, String url);

    List<Link> findAll();

    void updateLastUpdated(Long id, LocalDateTime lastUpdated);
}
