package ru.mipt.testing.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.mipt.testing.dto.question.AnswerRequest;
import ru.mipt.testing.dto.question.AnswerResponse;
import ru.mipt.testing.entity.Answer;
import ru.mipt.testing.entity.Question;
import ru.mipt.testing.mapper.AnswerMapper;
import ru.mipt.testing.repository.AnswerRepository;
import ru.mipt.testing.repository.QuestionRepository;

@Service
@RequiredArgsConstructor
public class AnswerService {

    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final AnswerMapper answerMapper;

    @Transactional
    public AnswerResponse createAnswer(Long questionId, AnswerRequest request) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Вопрос с id=" + questionId + " не найден"));
        Answer saved = answerRepository.save(answerMapper.toEntity(request, question));
        return answerMapper.toResponse(saved, true);
    }

    @Transactional
    public AnswerResponse updateAnswer(Long answerId, AnswerRequest request) {
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Вариант ответа с id=" + answerId + " не найден"));
        answerMapper.updateEntity(answer, request);
        return answerMapper.toResponse(answerRepository.save(answer), true);
    }

    @Transactional
    public void deleteAnswer(Long answerId) {
        if (!answerRepository.existsById(answerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Вариант ответа с id=" + answerId + " не найден");
        }
        answerRepository.deleteById(answerId);
    }
}
