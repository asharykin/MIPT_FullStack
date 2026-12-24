package ru.mipt.testing.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.mipt.testing.dto.question.QuestionRequest;
import ru.mipt.testing.dto.question.QuestionResponse;
import ru.mipt.testing.entity.Question;
import ru.mipt.testing.entity.Test;

@Component
@RequiredArgsConstructor
public class QuestionMapper {

    private final AnswerMapper answerMapper;

    public Question toEntity(QuestionRequest request, Test test) {
        Question question = new Question();
        updateEntity(question, request);
        question.setTest(test);
        return question;
    }

    public void updateEntity(Question question, QuestionRequest request) {
        question.setText(request.getText());
        question.setScore(request.getScore());
        question.setType(request.getType());
    }

    public QuestionResponse toResponse(Question question, boolean includeCorrect) {
        QuestionResponse response = new QuestionResponse();
        response.setId(question.getId());
        response.setTestId(question.getTest().getId());
        response.setText(question.getText());
        response.setScore(question.getScore());
        response.setType(question.getType());
        response.setAnswers(
                question.getAnswers().stream()
                        .map(a -> answerMapper.toResponse(a, includeCorrect))
                        .toList()
        );
        return response;
    }
}
