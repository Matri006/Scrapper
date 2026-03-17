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

@Repository
@RequiredArgsConstructor
@Slf4j
public class LinkRepository {
    private final Map<Long, Link> links = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Link save(Link link) {
        if (link.getId() == null) {
            link.setId(idGenerator.getAndIncrement());
        }
        links.put(link.getId(), link);
        return link;
    }

    public List<Link> findByChatId(Long chatId) {
        return links.values().stream()
                .filter(link -> link.getChatId().equals(chatId))
                .collect(Collectors.toList());
    }

    public boolean existByUrlAndChatId(String url, Long chatId) {
        return links.values().stream()
                .anyMatch(link -> link.getUrl().equals(url) && link.getChatId().equals(chatId));
    }

    public void remove(Long chatId, String url) {
        List<Long> keysToRemove = links.entrySet().stream()
                .filter(entry -> {
                    Link link = entry.getValue();
                    return link != null
                            && link.getChatId().equals(chatId)
                            && link.getUrl().equals(url);
                })
                .map(Map.Entry::getKey)
                .toList();
        keysToRemove.forEach(links::remove);

        log.info("Удалено {} ссылок для чата {} с url {}", keysToRemove.size(), chatId, url);
    }

    public List<Link> findAll() {
        return List.copyOf(links.values());
    }

    public void updateLastUpdated(Long id, LocalDateTime lastUpdated) {
        Link link = links.get(id);
        if (link != null) {
            link.setLastUpdated(lastUpdated);
            log.debug("Обновлена дата для ссылки id={}: {}", id, lastUpdated);
        }
    }
}
