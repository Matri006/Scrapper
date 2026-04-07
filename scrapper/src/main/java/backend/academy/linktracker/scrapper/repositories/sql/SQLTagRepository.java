package backend.academy.linktracker.scrapper.repositories.sql;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.Tag;
import backend.academy.linktracker.scrapper.repositories.TagRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository("SQLTagRepository")
@RequiredArgsConstructor
public class SQLTagRepository implements TagRepository {
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    private static final String INSERT_SQL = "INSERT INTO tags (link_id, tag) VALUES (:linkId, :tag)";
    private static final String SELECT_BY_LINK = "SELECT id, link_id, tag FROM tags WHERE link_id = :linkId";
    private static final String DELETE_BY_LINK = "DELETE FROM tags WHERE link_id = :linkId";

    private final RowMapper<Tag> tagRowMapper = (rs, rowNum) -> {
        Tag tag = new Tag();
        tag.setId(rs.getLong("id"));
        tag.setTag(rs.getString("tag"));
        Link link = new Link();
        link.setId(rs.getLong("link_id"));
        tag.setLink(link);
        return tag;
    };

    @Override
    public Tag save(Tag tag) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("linkId", tag.getLink().getId())
                .addValue("tag", tag.getTag());

        namedParameterJdbcTemplate.update(INSERT_SQL, params, keyHolder, new String[] {"id"});

        Number key = keyHolder.getKey();
        if (key != null) {
            tag.setId(key.longValue());
        }
        return tag;
    }

    @Override
    public List<Tag> findByLinkId(Long linkId) {
        return namedParameterJdbcTemplate.query(SELECT_BY_LINK, Map.of("linkId", linkId), tagRowMapper);
    }

    @Override
    public void deleteByLinkId(Long linkId) {
        namedParameterJdbcTemplate.update(DELETE_BY_LINK, Map.of("linkId", linkId));
    }
}
