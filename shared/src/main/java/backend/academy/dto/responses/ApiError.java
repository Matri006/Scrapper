package backend.academy.dto.responses;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiError {
    private String description;
    private int code;
    private String exceptionName;
    private String exceptionMessage;
    private List<String> stackTrace;
}
