package backend.academy.linktracker.scrapper.repositories.orm;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.orm.jpa.JpaLinkRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class OrmLinkRepository implements LinkRepository {
    private final JpaLinkRepository repository;

    @Override
    public Link save(Link link) {
        return repository.save(link);
    }

    @Override
    public List<Link> findByChatId(Long chatId) {
        return repository.findById(chatId).stream().toList();
    }

    @Override
    public boolean existByUrlAndChatId(String url, Long chatId) {
        return repository.findByUrlAndId(url, chatId).isPresent();
    }

    @Override
    public void remove(Long chatId, String url) {
        repository.deleteByUrlAndId(url, chatId);
    }

    @Override
    public List<Link> findAll() {
        return repository.findAll();
    }

    @Override
    public void updateLastUpdated(Long id, LocalDateTime lastUpdated) {
        repository.findById(id).ifPresent(link -> {
            link.setLastUpdated(lastUpdated);
            repository.save(link);
        });
    }

    @Override
    public Page<Link> findByChatId(Long chatId, Pageable pageable) {
        return repository.findByChatId(chatId, pageable);
    }

    @Override
    public Page<Link> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }
}
