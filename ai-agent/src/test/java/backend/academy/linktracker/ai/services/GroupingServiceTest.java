package backend.academy.linktracker.ai.services;
import backend.academy.kafka.LinkUpdateEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GroupingServiceTest {

    @Test
    void shouldGroupMultipleEvents() {
        GroupingService service = new GroupingService();

        Long chatId = 1L;

        LinkUpdateEvent e1 = LinkUpdateEvent.newBuilder()
            .setId(1L)
            .setUrl("https://test.com/1")
            .setAuthor("test")
            .setDescription("first")
            .setPriority("LOW")
            .setChatIds(List.of(chatId))
            .build();

        LinkUpdateEvent e2 = LinkUpdateEvent.newBuilder()
            .setId(2L)
            .setUrl("https://test.com/2")
            .setAuthor("test")
            .setDescription("second")
            .setPriority("HIGH")
            .setChatIds(List.of(chatId))
            .build();

        service.add(e1);
        service.add(e2);

        List<LinkUpdateEvent> result = service.flush();

        assertEquals(1, result.size());

        LinkUpdateEvent grouped = result.getFirst();

        assertTrue(grouped.getDescription().contains("1. first"));
        assertTrue(grouped.getDescription().contains("2. second"));
        assertEquals("HIGH", grouped.getPriority());
        assertEquals(List.of(chatId), grouped.getChatIds());
    }

    @Test
    void shouldNotGroupSingleEvent() {
        GroupingService service = new GroupingService();

        Long chatId = 1L;

        LinkUpdateEvent e1 = LinkUpdateEvent.newBuilder()
            .setId(1L)
            .setUrl("https://test.com/1")
            .setAuthor("test")
            .setDescription("only one")
            .setPriority("MEDIUM")
            .setChatIds(List.of(chatId))
            .build();

        service.add(e1);

        List<LinkUpdateEvent> result = service.flush();

        assertEquals(1, result.size());
        assertEquals("only one", result.getFirst().getDescription());
    }
}
