package backend.academy.linktracker.scrapper.repositories.sql;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import jakarta.annotation.PostConstruct;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository("SQLinkRepository")
@RequiredArgsConstructor
public class SQLinkRepository implements LinkRepository {
    private final JdbcTemplate jdbcTemplate;
    private final SQLChatRepository chatRepository;
    private RowMapper<Link> linkRowMapper;

    @PostConstruct
    public void init() {
        linkRowMapper = (rs, rowNum) -> {
            Link link = new Link();
            link.setId(rs.getLong("id"));
            link.setUrl(rs.getString("url"));

            Long chatId = rs.getLong("chat_id");
            Chat chat = chatRepository.findById(chatId).orElse(null);
            link.setChat(chat);

            Timestamp lastUpdated = rs.getTimestamp("last_updated");
            if (lastUpdated != null) {
                link.setLastUpdated(lastUpdated.toLocalDateTime());
            }

            Timestamp lastChecked = rs.getTimestamp("last_checked");
            if (lastChecked != null) {
                link.setLastChecked(lastChecked.toLocalDateTime());
            }

            link.setType(rs.getString("type"));

            return link;
        };
    }

    @Override
    public Link save(Link link) {
        String checkSql = "SELECT COUNT(*) FROM links WHERE url = ? AND chat_id = ?";
        Integer count = jdbcTemplate.queryForObject(
                checkSql, Integer.class, link.getUrl(), link.getChat().getId());
        if (count != null && count > 0) {
            String selectSql =
                    "SELECT id, url, chat_id, last_updated, last_checked, type FROM links WHERE url = ? AND chat_id = ?";
            return jdbcTemplate.queryForObject(
                    selectSql, linkRowMapper, link.getUrl(), link.getChat().getId());
        }
        String insertSql = "INSERT INTO links (url, chat_id, last_updated, last_checked, type) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(
                connection -> {
                    PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, link.getUrl());
                    ps.setLong(2, link.getChat().getId());
                    ps.setTimestamp(3, Timestamp.valueOf(link.getLastUpdated()));
                    ps.setTimestamp(4, Timestamp.valueOf(link.getLastChecked()));
                    ps.setString(5, link.getType());
                    return ps;
                },
                keyHolder);
        if (keyHolder.getKey() != null) {
            link.setId(keyHolder.getKey().longValue());
        }
        return link;
    }

    @Override
    public Page<Link> findByChatId(Long chatId) {
        String countSql = "SELECT COUNT(*) FROM links WHERE chat_id = ?";
        Integer total = jdbcTemplate.queryForObject(countSql, Integer.class, chatId);
        String sql = "SELECT id, url, chat_id, last_updated, last_checked, type FROM links WHERE chat_id = ?";
        List<Link> links = jdbcTemplate.query(sql, linkRowMapper, chatId);
        return new PageImpl<>(links, Pageable.unpaged(), total != null ? total : 0);
    }

    @Override
    public boolean existByUrlAndChatId(String url, Long chatId) {
        String sql = "select count(*) from links where url = ? and chat_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, url, chatId);
        return count != null && count > 0;
    }

    @Override
    public void remove(Long chatId, String url) {
        String sql = "delete from links where chat_id = ? and url = ?";
        jdbcTemplate.update(sql, chatId, url);
    }

    @Override
    public List<Link> findAll() {
        String sql = "select id, url, chat_id, last_updated, last_checked, type from links";
        return jdbcTemplate.query(sql, linkRowMapper);
    }

    @Override
    public void updateLastUpdated(Long id, LocalDateTime lastUpdated) {
        String sql = "update links set last_updated = ? where id = ?";
        jdbcTemplate.update(sql, lastUpdated, id);
    }

    @Override
    public Page<Link> findByChatId(Long chatId, Pageable pageable) {
        String countSql = "SELECT COUNT(*) FROM links WHERE chat_id = ?";
        Long total = jdbcTemplate.queryForObject(countSql, Long.class, chatId);
        if (pageable.isUnpaged()) {
            String sql = "SELECT id, url, chat_id, last_updated, last_checked, type FROM links WHERE chat_id = ?";
            List<Link> content = jdbcTemplate.query(sql, linkRowMapper, chatId);
            return new PageImpl<>(content, pageable, total != null ? total : 0);
        }
        String orderBy = "id ASC";
        if (pageable.getSort().isSorted()) {
            orderBy = pageable.getSort().stream()
                .map(order -> order.getProperty() + " " + order.getDirection().name())
                .reduce((a, b) -> a + ", " + b)
                .orElse("id ASC");
        }
        String sql = "SELECT id, url, chat_id, last_updated, last_checked, type FROM links "
            + "WHERE chat_id = ? "
            + "ORDER BY " + orderBy + " "
            + "LIMIT ? OFFSET ?";

        List<Link> content = jdbcTemplate.query(sql, linkRowMapper, chatId, pageable.getPageSize(), pageable.getOffset());
        return new PageImpl<>(content, pageable, total != null ? total : 0);
    }

    @Override
    public Page<Link> findAll(Pageable pageable) {
        String countSql = "SELECT COUNT(*) FROM links";
        Long total = jdbcTemplate.queryForObject(countSql, Long.class);
        String orderBy = "id ASC";
        if (pageable.getSort().isSorted()) {
            orderBy = pageable.getSort().stream()
                    .map(order ->
                            order.getProperty() + " " + order.getDirection().name())
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("id ASC");
        }

        String sql = "SELECT id, url, chat_id, last_updated, last_checked, type FROM links " + "ORDER BY " + orderBy
                + " " + "LIMIT ? OFFSET ?";

        List<Link> content = jdbcTemplate.query(sql, linkRowMapper, pageable.getPageSize(), pageable.getOffset());
        return new PageImpl<>(content, pageable, total != null ? total : 0);
    }
}
