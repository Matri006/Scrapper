package backend.academy.linktracker.scrapper.repositories.orm.jpa;

import backend.academy.linktracker.scrapper.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JpaTagRepository extends JpaRepository<Tag, Long> {
    List<Tag> findByLinkId(Long linkId);

    void deleteByLinkId(Long linkId);
}
