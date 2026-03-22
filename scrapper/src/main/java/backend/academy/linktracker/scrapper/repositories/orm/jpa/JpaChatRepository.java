package backend.academy.linktracker.scrapper.repositories.orm.jpa;


import backend.academy.linktracker.scrapper.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JpaChatRepository extends JpaRepository<Chat, Long> {
    boolean existsById(Long id);
    void deleteById(Long id);
}
