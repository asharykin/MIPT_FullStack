package ru.mipt.testing.dto.question;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnswerResponse {
    private Long id;
    private Long questionId;
    private String text;
    private Boolean isCorrect;
}
