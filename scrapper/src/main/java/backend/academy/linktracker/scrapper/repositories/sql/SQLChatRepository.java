package backend.academy.linktracker.scrapper.repositories.sql;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository("SQLChatRepository")
@RequiredArgsConstructor
public class SQLChatRepository implements ChatRepository {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Chat> chatRowMapper = (rs, rowNum) -> {
        Chat chat = new Chat();
        chat.setId(rs.getLong("id"));
        chat.setRegisteredAt(rs.getTimestamp("registered_at").toLocalDateTime());
        return chat;
    };

    @Override
    public Optional<Chat> findById(Long id) {
        String sql = "select id, registered_at from users where id = ?";

        try {
            Chat chat = jdbcTemplate.queryForObject(sql, chatRowMapper, id);
            return Optional.ofNullable(chat);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void save(Chat chat) {
        String sql =
                "insert into users (id, registered_at) values (?, ?) on conflict (id) do update set registered_at = excluded.registered_at";
        jdbcTemplate.update(sql, chat.getId(), chat.getRegisteredAt());
    }

    @Override
    public boolean exists(Long chatId) {
        String sql = "select count(*) from users where id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, chatId);
        return count != null && count > 0;
    }

    @Override
    public void removeChat(Long chatId) {
        String sql = "delete from users where id = ?";
        jdbcTemplate.update(sql, chatId);
    }
}
