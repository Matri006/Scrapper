package backend.academy.linktracker.scrapper.repositories.sql;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.Tag;
import backend.academy.linktracker.scrapper.repositories.TagRepository;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository("SQLTagRepository")
@RequiredArgsConstructor
public class SQLTagRepository implements TagRepository {
    private final JdbcTemplate jdbcTemplate;
    private final SQLinkRepository linkRepository;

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
        String sql = "insert into tags (link_id, tag) values (?, ?) returning id";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(
                connection -> {
                    PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                    ps.setLong(1, tag.getLink().getId());
                    ps.setString(2, tag.getTag());
                    return ps;
                },
                keyHolder);
        if (keyHolder.getKey() != null) {
            tag.setId(keyHolder.getKey().longValue());
        }
        return tag;
    }

    @Override
    public List<Tag> findByLinkId(Long linkId) {
        String sql = "select id, link_id, tag from tags where link_id = ?";
        return jdbcTemplate.query(sql, tagRowMapper, linkId);
    }

    @Override
    public void deleteByLinkId(Long linkId) {
        String sql = "delete from tags where link_id = ?";
        jdbcTemplate.update(sql, linkId);
    }
}
