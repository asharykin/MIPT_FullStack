package ru.mipt.testing.dto.question;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class QuestionResponse {
    private Long id;
    private Long testId;
    private String text;
    private Integer score;
    private String type;
    private List<AnswerResponse> answers;
}
