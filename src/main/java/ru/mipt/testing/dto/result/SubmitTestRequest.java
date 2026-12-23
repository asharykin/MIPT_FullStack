package ru.mipt.testing.dto.result;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class SubmitTestRequest {

    @NotEmpty(message = "Список ответов не может быть пустым")
    @Valid
    private List<UserAnswerItem> answers;
}
