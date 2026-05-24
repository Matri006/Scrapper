package backend.academy.linktracker.ai.services;

import backend.academy.kafka.LinkUpdateEvent;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class GroupingService {

    private final Map<Long, List<LinkUpdateEvent>> buffer =
        new ConcurrentHashMap<>();

    public void add(LinkUpdateEvent event) {
        for (Long chatId : event.getChatIds()) {
            buffer.computeIfAbsent(chatId, k -> new ArrayList<>())
                .add(event);
        }
    }

    public List<LinkUpdateEvent> flush() {
        List<LinkUpdateEvent> result = new ArrayList<>();

        for (var entry : buffer.entrySet()) {
            result.add(group(entry.getKey(), entry.getValue()));
        }

        buffer.clear();
        return result;
    }

    private LinkUpdateEvent group(Long chatId, List<LinkUpdateEvent> events) {
        if (events.size() == 1) {
            return events.getFirst();
        }

        String description = IntStream.range(0, events.size())
            .mapToObj(i -> (i + 1) + ". " + events.get(i).getDescription())
            .collect(Collectors.joining("\n"));

        String priority = events.stream()
            .map(LinkUpdateEvent::getPriority)
            .max(Comparator.comparingInt(this::priorityRank))
            .orElse("MEDIUM");

        return LinkUpdateEvent.newBuilder()
            .setId(events.getFirst().getId())
            .setUrl(events.getFirst().getUrl())
            .setAuthor(events.getFirst().getAuthor())
            .setDescription(description)
            .setChatIds(List.of(chatId))
            .setPriority(priority)
            .build();
    }

    private int priorityRank(String priority) {
        return switch (priority) {
            case "HIGH" -> 3;
            case "MEDIUM" -> 2;
            default -> 1;
        };
    }
}
