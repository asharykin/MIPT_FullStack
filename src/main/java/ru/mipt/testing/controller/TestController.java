package ru.mipt.testing.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.mipt.testing.dto.test.TestRequest;
import ru.mipt.testing.dto.test.TestResponse;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tests")
public class TestController {

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TestResponse>> getAllTests() {
        TestResponse response = new TestResponse();
        response.setId(1L);
        response.setSubjectId(1L);
        response.setName("Матан: Пределы");
        response.setPassScore(70);
        response.setStartTime(LocalDateTime.now());
        response.setEndTime(LocalDateTime.now().plusDays(5));
        response.setDuration(45);
        response.setAccessKey("MIPT-101");
        response.setCreatedBy(1L);

        return ResponseEntity.ok(List.of(response));
    }

    @GetMapping("/access")
    public ResponseEntity<TestResponse> getTestByAccessKey(@RequestParam("key") String accessKey) {
        TestResponse response = new TestResponse();
        response.setId(1L);
        response.setSubjectId(1L);
        response.setName("Тест по ключу: " + accessKey);
        response.setPassScore(70);
        response.setStartTime(LocalDateTime.now());
        response.setEndTime(LocalDateTime.now().plusDays(1));
        response.setDuration(45);
        response.setAccessKey(accessKey);
        response.setCreatedBy(1L);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestResponse> getTestById(@PathVariable Long id) {
        TestResponse response = new TestResponse();
        response.setId(id);
        response.setSubjectId(1L);
        response.setName("Матан: Пределы");
        response.setPassScore(70);
        response.setStartTime(LocalDateTime.now());
        response.setEndTime(LocalDateTime.now().plusDays(5));
        response.setDuration(45);
        response.setAccessKey("MIPT-101");
        response.setCreatedBy(1L);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TestResponse> createTest(@Valid @RequestBody TestRequest request) {
        TestResponse response = new TestResponse();
        response.setId(2L);
        response.setSubjectId(request.getSubjectId());
        response.setName(request.getName());
        response.setPassScore(request.getPassScore());
        response.setStartTime(request.getStartTime());
        response.setEndTime(request.getEndTime());
        response.setDuration(request.getDuration());
        response.setAccessKey("MIPT-NEW");
        response.setCreatedBy(1L);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TestResponse> updateTest(@PathVariable Long id, @Valid @RequestBody TestRequest request) {
        TestResponse response = new TestResponse();
        response.setId(id);
        response.setSubjectId(request.getSubjectId());
        response.setName(request.getName());
        response.setPassScore(request.getPassScore());
        response.setStartTime(request.getStartTime());
        response.setEndTime(request.getEndTime());
        response.setDuration(request.getDuration());
        response.setAccessKey("MIPT-101");
        response.setCreatedBy(1L);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTest(@PathVariable Long id) {
        return ResponseEntity.noContent().build();
    }
}
