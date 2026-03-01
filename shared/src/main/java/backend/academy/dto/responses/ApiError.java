package backend.academy.dto.responses;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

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
