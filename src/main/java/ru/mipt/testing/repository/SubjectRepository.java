package ru.mipt.testing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mipt.testing.entity.Subject;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    boolean existsByNameIgnoreCase(String name);
}
