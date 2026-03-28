package backend.academy.dto.responses;

import java.util.Collection;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListLink {
    private Long chatId;
    private List<LinkResponse> response;

    private int totalPages;
    private int currentPage;
    private long totalElements;
    private int pageSize;
    private boolean hasNext;
    private boolean hasPrevious;

    public Collection<Object> links() {
        return null;
    }

    public ListLink(Long chatId, List<LinkResponse> response) {
        this.chatId = chatId;
        this.response = response;
    }
}
