package backend.academy.linktracker.scrapper.outbox.repositories;

import backend.academy.linktracker.scrapper.outbox.entity.OutboxEvent;
import backend.academy.linktracker.scrapper.outbox.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {
    List<OutboxEvent> findTop100ByStatusOrderByCreatedAtAsc(Status status);
}
