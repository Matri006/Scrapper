package backend.academy.linktracker.scrapper.repositories.orm;

import backend.academy.linktracker.scrapper.entity.Tag;
import backend.academy.linktracker.scrapper.repositories.TagRepository;
import backend.academy.linktracker.scrapper.repositories.orm.jpa.JpaTagRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@AllArgsConstructor
public class OrmTagRepository implements TagRepository {
    private final JpaTagRepository jpaTagRepository;


    @Override
    public Tag save(Tag tag) {
        return jpaTagRepository.save(tag);
    }

    @Override
    public List<Tag> findByLinkId(Long linkId) {
        return jpaTagRepository.findByLinkId(linkId);
    }

    @Override
    public void deleteByLinkId(Long linkId) {
        jpaTagRepository.deleteByLinkId(linkId);
    }
}
