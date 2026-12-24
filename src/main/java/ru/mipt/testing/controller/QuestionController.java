package ru.mipt.testing.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.mipt.testing.dto.question.AnswerRequest;
import ru.mipt.testing.dto.question.AnswerResponse;
import ru.mipt.testing.dto.question.QuestionRequest;
import ru.mipt.testing.dto.question.QuestionResponse;
import ru.mipt.testing.service.AnswerService;
import ru.mipt.testing.service.QuestionService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;
    private final AnswerService answerService;

    @GetMapping("/tests/{testId}/questions")
    public ResponseEntity<List<QuestionResponse>> getQuestionsByTest(
            @PathVariable Long testId,
            Authentication authentication
    ) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return ResponseEntity.ok(questionService.getQuestionsByTestId(testId, isAdmin));
    }

    @PostMapping("/tests/{testId}/questions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<QuestionResponse> addQuestion(
            @PathVariable Long testId,
            @Valid @RequestBody QuestionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(questionService.createQuestion(testId, request));
    }

    @PutMapping("/questions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<QuestionResponse> updateQuestion(
            @PathVariable Long id,
            @Valid @RequestBody QuestionRequest request
    ) {
        return ResponseEntity.ok(questionService.updateQuestion(id, request));
    }

    @DeleteMapping("/questions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/questions/{questionId}/answers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnswerResponse> addAnswer(
            @PathVariable Long questionId,
            @Valid @RequestBody AnswerRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(answerService.createAnswer(questionId, request));
    }

    @PutMapping("/answers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnswerResponse> updateAnswer(
            @PathVariable Long id,
            @Valid @RequestBody AnswerRequest request
    ) {
        return ResponseEntity.ok(answerService.updateAnswer(id, request));
    }

    @DeleteMapping("/answers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAnswer(@PathVariable Long id) {
        answerService.deleteAnswer(id);
        return ResponseEntity.noContent().build();
    }
}
