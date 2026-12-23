package ru.mipt.testing.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.mipt.testing.dto.result.SubmitTestRequest;
import ru.mipt.testing.dto.result.TestStatisticsResponse;
import ru.mipt.testing.dto.result.UserTestResultResponse;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ResultController {

    @PostMapping("/tests/{testId}/submit")
    public ResponseEntity<UserTestResultResponse> submitTest(@PathVariable Long testId, @Valid @RequestBody SubmitTestRequest payload) {
        UserTestResultResponse response = new UserTestResultResponse();
        response.setId(501L);
        response.setUserId(1L);
        response.setTestId(testId);
        response.setTestName("Матан: Пределы");
        response.setScore(90);
        response.setPassed(true);
        response.setCompletedAt(LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/tests/{testId}/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TestStatisticsResponse> getTestStatistics(@PathVariable Long testId) {
        TestStatisticsResponse response = new TestStatisticsResponse();
        response.setTestId(testId);
        response.setTotalAttempts(120);
        response.setAverageScore(78.4);
        response.setPassRatePercent(84.5);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/results")
    public ResponseEntity<List<UserTestResultResponse>> getCurrentUserResults() {
        UserTestResultResponse response = new UserTestResultResponse();
        response.setId(501L);
        response.setUserId(1L);
        response.setTestId(1L);
        response.setTestName("Матан: Пределы");
        response.setScore(90);
        response.setPassed(true);
        response.setCompletedAt(LocalDateTime.now().minusHours(2));

        return ResponseEntity.ok(List.of(response));
    }
}
