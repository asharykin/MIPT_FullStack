package ru.mipt.testing.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.mipt.testing.dto.subject.SubjectRequest;
import ru.mipt.testing.dto.subject.SubjectResponse;

import java.util.List;

@RestController
@RequestMapping("/api/v1/subjects")
public class SubjectController {

    @GetMapping
    public ResponseEntity<List<SubjectResponse>> getAllSubjects() {
        SubjectResponse s1 = new SubjectResponse();
        s1.setId(1L);
        s1.setName("Математика");

        SubjectResponse s2 = new SubjectResponse();
        s2.setId(2L);
        s2.setName("Физика");

        return ResponseEntity.ok(List.of(s1, s2));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SubjectResponse> createSubject(@Valid @RequestBody SubjectRequest request) {
        SubjectResponse response = new SubjectResponse();
        response.setId(3L);
        response.setName(request.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SubjectResponse> updateSubject(@PathVariable Long id, @Valid @RequestBody SubjectRequest request) {
        SubjectResponse response = new SubjectResponse();
        response.setId(id);
        response.setName(request.getName());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {
        return ResponseEntity.noContent().build();
    }
}
