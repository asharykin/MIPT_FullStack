package ru.mipt.testing.mapper;

import org.springframework.stereotype.Component;
import ru.mipt.testing.dto.question.AnswerRequest;
import ru.mipt.testing.dto.question.AnswerResponse;
import ru.mipt.testing.entity.Answer;
import ru.mipt.testing.entity.Question;

@Component
public class AnswerMapper {

    public Answer toEntity(AnswerRequest request, Question question) {
        Answer answer = new Answer();
        updateEntity(answer, request);
        answer.setQuestion(question);
        return answer;
    }

    public void updateEntity(Answer answer, AnswerRequest request) {
        answer.setText(request.getText());
        answer.setIsCorrect(request.getIsCorrect());
    }

    public AnswerResponse toResponse(Answer answer, boolean includeCorrect) {
        AnswerResponse response = new AnswerResponse();
        response.setId(answer.getId());
        response.setQuestionId(answer.getQuestion().getId());
        response.setText(answer.getText());
        response.setIsCorrect(includeCorrect ? answer.getIsCorrect() : null);
        return response;
    }
}
