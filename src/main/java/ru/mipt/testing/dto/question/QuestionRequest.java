package ru.mipt.testing.dto.question;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuestionRequest {

    @NotBlank(message = "Текст вопроса обязателен")
    private String text;

    @NotNull(message = "Балл за вопрос обязателен")
    @Min(value = 1, message = "Балл за вопрос должен быть больше 0")
    private Integer score;

    @NotBlank(message = "Тип вопроса обязателен")
    @Pattern(
        regexp = "SINGLE_CHOICE|MULTIPLE_CHOICE|TEXT_RESPONSE",
        message = "Тип должен быть SINGLE_CHOICE, MULTIPLE_CHOICE или TEXT_RESPONSE"
    )
    private String type;
}
