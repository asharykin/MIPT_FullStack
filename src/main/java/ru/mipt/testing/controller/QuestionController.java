package ru.mipt.testing.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.mipt.testing.dto.question.AnswerRequest;
import ru.mipt.testing.dto.question.AnswerResponse;
import ru.mipt.testing.dto.question.QuestionRequest;
import ru.mipt.testing.dto.question.QuestionResponse;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class QuestionController {

    @GetMapping("/tests/{testId}/questions")
    public ResponseEntity<List<QuestionResponse>> getQuestionsByTest(@PathVariable Long testId) {
        AnswerResponse a1 = new AnswerResponse();
        a1.setId(101L);
        a1.setQuestionId(10L);
        a1.setText("0");
        a1.setIsCorrect(false);

        AnswerResponse a2 = new AnswerResponse();
        a2.setId(102L);
        a2.setQuestionId(10L);
        a2.setText("1");
        a2.setIsCorrect(true);

        QuestionResponse q = new QuestionResponse();
        q.setId(10L);
        q.setTestId(testId);
        q.setText("Чему равен предел sin(x)/x при x -> 0?");
        q.setScore(10);
        q.setType("SINGLE_CHOICE");
        q.setAnswers(List.of(a1, a2));

        return ResponseEntity.ok(List.of(q));
    }

    @PostMapping("/tests/{testId}/questions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<QuestionResponse> addQuestion(@PathVariable Long testId, @Valid @RequestBody QuestionRequest request) {
        QuestionResponse response = new QuestionResponse();
        response.setId(11L);
        response.setTestId(testId);
        response.setText(request.getText());
        response.setScore(request.getScore());
        response.setType(request.getType());
        response.setAnswers(List.of());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/questions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<QuestionResponse> updateQuestion(@PathVariable Long id, @Valid @RequestBody QuestionRequest request) {
        QuestionResponse response = new QuestionResponse();
        response.setId(id);
        response.setTestId(1L);
        response.setText(request.getText());
        response.setScore(request.getScore());
        response.setType(request.getType());
        response.setAnswers(List.of());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/questions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/questions/{questionId}/answers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnswerResponse> addAnswer(@PathVariable Long questionId, @Valid @RequestBody AnswerRequest request) {
        AnswerResponse response = new AnswerResponse();
        response.setId(103L);
        response.setQuestionId(questionId);
        response.setText(request.getText());
        response.setIsCorrect(request.getIsCorrect());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/answers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnswerResponse> updateAnswer(@PathVariable Long id, @Valid @RequestBody AnswerRequest request) {
        AnswerResponse response = new AnswerResponse();
        response.setId(id);
        response.setQuestionId(10L);
        response.setText(request.getText());
        response.setIsCorrect(request.getIsCorrect());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/answers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAnswer(@PathVariable Long id) {
        return ResponseEntity.noContent().build();
    }
}
