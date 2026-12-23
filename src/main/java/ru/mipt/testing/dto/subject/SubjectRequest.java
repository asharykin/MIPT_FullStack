package ru.mipt.testing.dto.subject;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubjectRequest {

    @NotBlank(message = "Название предмета обязательно")
    @Size(max = 100, message = "Название предмета не должно превышать 100 символов")
    private String name;
}
