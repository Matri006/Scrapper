package backend.academy.linktracker.scrapper.repositories.orm.jpa;

import backend.academy.linktracker.scrapper.entity.Link;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JpaLinkRepository extends JpaRepository<Link, Long> {
    Optional<Link> findById(Long chatId);
    Optional<Link> findByUrlAndId(String url, Long chatId);
    void deleteByUrlAndId(String url, Long chatId);
}
