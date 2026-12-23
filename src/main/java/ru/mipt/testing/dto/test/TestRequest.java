package ru.mipt.testing.dto.test;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class TestRequest {

    @NotNull(message = "ID предмета обязателен")
    private Long subjectId;

    @NotBlank(message = "Название теста обязательно")
    @Size(max = 200, message = "Название теста не должно превышать 200 символов")
    private String name;

    @NotNull(message = "Проходной балл обязателен")
    @Min(value = 0, message = "Проходной балл не может быть отрицательным")
    private Integer passScore;

    @NotNull(message = "Время начала обязательно")
    private LocalDateTime startTime;

    @NotNull(message = "Время окончания обязательно")
    private LocalDateTime endTime;

    @NotNull(message = "Длительность теста обязательна")
    @Min(value = 1, message = "Длительность должна быть не менее 1 минуты")
    private Integer duration;
}
