package backend.academy.linktracker.scrapper.repositories;

import backend.academy.linktracker.scrapper.entity.Tag;
import java.util.List;

public interface TagRepository {
    Tag save(Tag tag);

    List<Tag> findByLinkId(Long linkId);

    void deleteByLinkId(Long linkId);
}
