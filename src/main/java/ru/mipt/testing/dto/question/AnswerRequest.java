package ru.mipt.testing.dto.question;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnswerRequest {

    @NotBlank(message = "Текст ответа обязателен")
    @Size(max = 200, message = "Текст ответа не должен превышать 200 символов")
    private String text;

    @NotNull(message = "Флаг правильности ответа обязателен")
    private Boolean isCorrect;
}
