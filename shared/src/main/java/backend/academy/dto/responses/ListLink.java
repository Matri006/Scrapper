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

    public Collection<Object> links() {
        return null;
    }
}
