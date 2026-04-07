package backend.academy.linktracker.scrapper.repositories.sql;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import jakarta.annotation.PostConstruct;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository("SQLinkRepository")
@RequiredArgsConstructor
public class SQLinkRepository implements LinkRepository {
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final SQLChatRepository chatRepository;
    private RowMapper<Link> linkRowMapper;

    private static final String INSERT_SQL =
            "INSERT INTO links (url, chat_id, last_updated, last_checked, type) VALUES (:url, :chatId, :lastUpdated, :lastChecked, :type)";
    private static final String FIND_BY_URL_AND_CHAT =
            "SELECT id, url, chat_id, last_updated, last_checked, type FROM links WHERE url = :url AND chat_id = :chatId";
    private static final String COUNT_BY_URL_AND_CHAT =
            "SELECT COUNT(*) FROM links WHERE url = :url AND chat_id = :chatId";
    private static final String COUNT_SQL = "SELECT COUNT(*) FROM links";
    private static final String COUNT_BY_CHAT = "SELECT COUNT(*) FROM links WHERE chat_id = :chatId";
    private static final String SELECT_BY_CHAT =
            "SELECT id, url, chat_id, last_updated, last_checked, type FROM links WHERE chat_id = :chatId";
    private static final String SELECT_ALL = "SELECT id, url, chat_id, last_updated, last_checked, type FROM links";
    private static final String UPDATE_LAST_UPDATED_SQL = "UPDATE links SET last_updated = :lastUpdated WHERE id = :id";
    private static final String DELETE_SQL = "DELETE FROM links WHERE chat_id = :chatId AND url = :url";
    private static final String SELECT_PAGED =
            "SELECT id, url, chat_id, last_updated, last_checked, type FROM links ORDER BY id ASC LIMIT :limit OFFSET :offset";
    private static final String SELECT_BY_CHAT_PAGED =
            "SELECT id, url, chat_id, last_updated, last_checked, type FROM links WHERE chat_id = :chatId ORDER BY id ASC LIMIT :limit OFFSET :offset";

    @PostConstruct
    public void init() {
        linkRowMapper = (rs, rowNum) -> {
            Link link = new Link();
            link.setId(rs.getLong("id"));
            link.setUrl(rs.getString("url"));
            Chat chat = chatRepository.findById(rs.getLong("chat_id")).orElse(null);
            link.setChat(chat);
            Timestamp lu = rs.getTimestamp("last_updated");
            if (lu != null) link.setLastUpdated(lu.toLocalDateTime());
            Timestamp lc = rs.getTimestamp("last_checked");
            if (lc != null) link.setLastChecked(lc.toLocalDateTime());
            link.setType(rs.getString("type"));
            return link;
        };
    }

    @Override
    public Link save(Link link) {
        if (existByUrlAndChatId(link.getUrl(), link.getChat().getId())) {
            return namedParameterJdbcTemplate.queryForObject(
                    FIND_BY_URL_AND_CHAT,
                    Map.of("url", link.getUrl(), "chatId", link.getChat().getId()),
                    linkRowMapper);
        }
        KeyHolder keyHolder = new GeneratedKeyHolder();
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("url", link.getUrl())
                .addValue("chatId", link.getChat().getId())
                .addValue("lastUpdated", Timestamp.valueOf(link.getLastUpdated()))
                .addValue("lastChecked", Timestamp.valueOf(link.getLastChecked()))
                .addValue("type", link.getType());
        namedParameterJdbcTemplate.update(INSERT_SQL, params, keyHolder, new String[] {"id"});
        Number key = keyHolder.getKey();
        if (key != null) link.setId(key.longValue());
        return link;
    }

    @Override
    public Page<Link> findByChatId(Long chatId) {
        Integer total =
                namedParameterJdbcTemplate.queryForObject(COUNT_BY_CHAT, Map.of("chatId", chatId), Integer.class);
        List<Link> links = namedParameterJdbcTemplate.query(SELECT_BY_CHAT, Map.of("chatId", chatId), linkRowMapper);
        return new PageImpl<>(links, Pageable.unpaged(), total != null ? total : 0);
    }

    @Override
    public boolean existByUrlAndChatId(String url, Long chatId) {
        Integer count = namedParameterJdbcTemplate.queryForObject(
                COUNT_BY_URL_AND_CHAT, Map.of("url", url, "chatId", chatId), Integer.class);
        return count != null && count > 0;
    }

    @Override
    public void remove(Long chatId, String url) {
        namedParameterJdbcTemplate.update(DELETE_SQL, Map.of("chatId", chatId, "url", url));
    }

    @Override
    public List<Link> findAll() {
        return namedParameterJdbcTemplate.query(SELECT_ALL, Map.of(), linkRowMapper);
    }

    @Override
    public void updateLastUpdated(Long id, LocalDateTime lastUpdated) {
        namedParameterJdbcTemplate.update(
                UPDATE_LAST_UPDATED_SQL, Map.of("lastUpdated", Timestamp.valueOf(lastUpdated), "id", id));
    }

    @Override
    public Page<Link> findByChatId(Long chatId, Pageable pageable) {
        Long total = namedParameterJdbcTemplate.queryForObject(COUNT_BY_CHAT, Map.of("chatId", chatId), Long.class);
        long totalVal = (total != null) ? total : 0L;
        if (pageable.isUnpaged()) {
            List<Link> content =
                    namedParameterJdbcTemplate.query(SELECT_BY_CHAT, Map.of("chatId", chatId), linkRowMapper);
            return new PageImpl<>(content, pageable, totalVal);
        }
        Map<String, Object> params =
                Map.of("chatId", chatId, "limit", pageable.getPageSize(), "offset", pageable.getOffset());
        List<Link> content = namedParameterJdbcTemplate.query(SELECT_BY_CHAT_PAGED, params, linkRowMapper);
        return new PageImpl<>(content, pageable, totalVal);
    }

    @Override
    public Page<Link> findAll(Pageable pageable) {
        Long total = namedParameterJdbcTemplate.queryForObject(COUNT_SQL, Map.of(), Long.class);
        long totalVal = (total != null) ? total : 0L;
        Map<String, Object> params = Map.of("limit", pageable.getPageSize(), "offset", pageable.getOffset());
        List<Link> content = namedParameterJdbcTemplate.query(SELECT_PAGED, params, linkRowMapper);
        return new PageImpl<>(content, pageable, totalVal);
    }
}
