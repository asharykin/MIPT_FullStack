package ru.mipt.testing.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.mipt.testing.dto.question.QuestionRequest;
import ru.mipt.testing.dto.question.QuestionResponse;
import ru.mipt.testing.entity.Question;
import ru.mipt.testing.entity.Test;
import ru.mipt.testing.mapper.QuestionMapper;
import ru.mipt.testing.repository.QuestionRepository;
import ru.mipt.testing.repository.TestRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final TestRepository testRepository;
    private final QuestionMapper questionMapper;

    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestionsByTestId(Long testId, boolean isAdmin) {
        if (!testRepository.existsById(testId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест с id=" + testId + " не найден");
        }
        return questionRepository.findByTestId(testId).stream()
                .map(q -> questionMapper.toResponse(q, isAdmin))
                .toList();
    }

    @Transactional
    public QuestionResponse createQuestion(Long testId, QuestionRequest request) {
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест с id=" + testId + " не найден"));
        Question saved = questionRepository.save(questionMapper.toEntity(request, test));
        return questionMapper.toResponse(saved, true);
    }

    @Transactional
    public QuestionResponse updateQuestion(Long questionId, QuestionRequest request) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Вопрос с id=" + questionId + " не найден"));
        questionMapper.updateEntity(question, request);
        return questionMapper.toResponse(questionRepository.save(question), true);
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        if (!questionRepository.existsById(questionId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Вопрос с id=" + questionId + " не найден");
        }
        questionRepository.deleteById(questionId);
    }
}
