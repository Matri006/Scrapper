package backend.academy.linktracker.scrapper.repositories.orm;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.orm.jpa.JpaLinkRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

@Repository("OrmLinkRepository")
@RequiredArgsConstructor
public class OrmLinkRepository implements LinkRepository {
    private final JpaLinkRepository repository;

    @Override
    public Link save(Link link) {
        return repository.save(link);
    }

    @Override
    public Page<Link> findByChatId(Long chatId) {
        Optional<Link> linkOpt = repository.findByChatId(chatId);
        List<Link> links = linkOpt.map(List::of).orElse(List.of());
        return new PageImpl<>(links);
    }

    @Override
    public boolean existByUrlAndChatId(String url, Long chatId) {
        return repository.existsByUrlAndChatId(url, chatId);
    }

    @Override
    public void remove(Long chatId, String url) {
        repository.deleteByUrlAndChatId(url, chatId);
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
