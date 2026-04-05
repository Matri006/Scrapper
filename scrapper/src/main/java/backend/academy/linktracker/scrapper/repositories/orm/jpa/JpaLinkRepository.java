package backend.academy.linktracker.scrapper.repositories.orm.jpa;

import backend.academy.linktracker.scrapper.entity.Link;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaLinkRepository extends JpaRepository<Link, Long> {
    Optional<Link> findByChatId(Long chatId);

    Optional<Link> findByUrlAndChatId(String url, Long chatId);

    void deleteByUrlAndChatId(String url, Long chatId);

    @EntityGraph(attributePaths = {"tags"})
    Page<Link> findByChatId(Long chatId, Pageable pageable);

    Page<Link> findAll(Pageable pageable);

    boolean existsByUrlAndChatId(String url, Long chatId);
}
