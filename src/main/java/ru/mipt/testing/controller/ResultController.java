package ru.mipt.testing.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.mipt.testing.dto.result.SubmitTestRequest;
import ru.mipt.testing.dto.result.TestStatisticsResponse;
import ru.mipt.testing.dto.result.UserTestResultResponse;
import ru.mipt.testing.service.ResultService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ResultController {

    private final ResultService resultService;

    @PostMapping("/tests/{testId}/submit")
    public ResponseEntity<UserTestResultResponse> submitTest(
            @PathVariable Long testId,
            @Valid @RequestBody SubmitTestRequest payload,
            Authentication authentication
    ) {
        return ResponseEntity.ok(resultService.submitTest(testId, payload, authentication.getName()));
    }

    @GetMapping("/tests/{testId}/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TestStatisticsResponse> getTestStatistics(@PathVariable Long testId) {
        return ResponseEntity.ok(resultService.getTestStatistics(testId));
    }

    @GetMapping("/results")
    public ResponseEntity<List<UserTestResultResponse>> getCurrentUserResults(Authentication authentication) {
        return ResponseEntity.ok(resultService.getCurrentUserResults(authentication.getName()));
    }
}
