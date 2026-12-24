package ru.mipt.testing.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.mipt.testing.dto.result.SubmitTestRequest;
import ru.mipt.testing.dto.result.TestStatisticsResponse;
import ru.mipt.testing.dto.result.UserAnswerItem;
import ru.mipt.testing.dto.result.UserTestResultResponse;
import ru.mipt.testing.entity.*;
import ru.mipt.testing.mapper.ResultMapper;
import ru.mipt.testing.repository.QuestionRepository;
import ru.mipt.testing.repository.TestRepository;
import ru.mipt.testing.repository.UserRepository;
import ru.mipt.testing.repository.UserTestResultRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResultService {

    private final TestRepository testRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final UserTestResultRepository resultRepository;
    private final ResultMapper resultMapper;

    @Transactional
    public UserTestResultResponse submitTest(Long testId, SubmitTestRequest request, String username) {
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест с id=" + testId + " не найден"));

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(test.getStartTime()) || now.isAfter(test.getEndTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Тест сейчас недоступен по времени");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        List<Question> questions = questionRepository.findByTestId(testId);
        Map<Long, UserAnswerItem> submittedMap = request.getAnswers().stream()
                .collect(Collectors.toMap(UserAnswerItem::getQuestionId, item -> item, (a, b) -> b));

        int totalScore = 0;
        for (Question question : questions) {
            UserAnswerItem userAnswer = submittedMap.get(question.getId());
            if (userAnswer != null && isAnswerCorrect(question, userAnswer)) {
                totalScore += question.getScore();
            }
        }

        UserTestResult result = new UserTestResult();
        result.setUser(user);
        result.setTest(test);
        result.setScore(totalScore);
        result.setPassed(totalScore >= test.getPassScore());
        result.setCompletedAt(now);

        return resultMapper.toResponse(resultRepository.save(result));
    }

    private boolean isAnswerCorrect(Question question, UserAnswerItem item) {
        String type = question.getType().toUpperCase();
        List<Answer> dbAnswers = question.getAnswers();

        if ("SINGLE_CHOICE".equals(type) || "MULTIPLE_CHOICE".equals(type)) {
            Set<Long> correctIds = dbAnswers.stream()
                    .filter(a -> Boolean.TRUE.equals(a.getIsCorrect()))
                    .map(Answer::getId)
                    .collect(Collectors.toSet());

            Set<Long> selectedIds = (item.getSelectedAnswerIds() != null)
                    ? new HashSet<>(item.getSelectedAnswerIds())
                    : Collections.emptySet();

            return !correctIds.isEmpty() && correctIds.equals(selectedIds);
        }

        if ("TEXT_RESPONSE".equals(type)) {
            if (item.getTextAnswer() == null || item.getTextAnswer().isBlank()) {
                return false;
            }
            String normalizedUserText = item.getTextAnswer().trim().toLowerCase();
            return dbAnswers.stream()
                    .filter(a -> Boolean.TRUE.equals(a.getIsCorrect()))
                    .anyMatch(a -> a.getText().trim().toLowerCase().equals(normalizedUserText));
        }

        return false;
    }

    @Transactional(readOnly = true)
    public List<UserTestResultResponse> getCurrentUserResults(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        return resultRepository.findByUserId(user.getId()).stream()
                .map(resultMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TestStatisticsResponse getTestStatistics(Long testId) {
        if (!testRepository.existsById(testId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест с id=" + testId + " не найден");
        }
        List<UserTestResult> results = resultRepository.findByTestId(testId);
        int totalAttempts = results.size();
        long passedCount = results.stream().filter(r -> Boolean.TRUE.equals(r.getPassed())).count();
        Double avgScore = resultRepository.findAverageScoreByTestId(testId);

        TestStatisticsResponse stats = new TestStatisticsResponse();
        stats.setTestId(testId);
        stats.setTotalAttempts(totalAttempts);
        stats.setAverageScore(avgScore != null ? avgScore : 0.0);
        stats.setPassRatePercent(totalAttempts > 0 ? (double) passedCount / totalAttempts * 100.0 : 0.0);
        return stats;
    }
}
