package ru.mipt.testing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mipt.testing.entity.Test;

import java.util.List;
import java.util.Optional;

public interface TestRepository extends JpaRepository<Test, Long> {
    List<Test> findBySubjectId(Long subjectId);
    Optional<Test> findByAccessKey(String accessKey);
    boolean existsByAccessKey(String accessKey);
}
