package ru.mipt.testing.dto.result;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class UserAnswerItem {

    @NotNull(message = "ID вопроса обязателен")
    private Long questionId;

    private List<Long> selectedAnswerIds;
    private String textAnswer;
}
