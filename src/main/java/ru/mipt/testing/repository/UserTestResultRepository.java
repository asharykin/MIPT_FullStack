package ru.mipt.testing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.mipt.testing.entity.UserTestResult;

import java.util.List;

public interface UserTestResultRepository extends JpaRepository<UserTestResult, Long> {
    List<UserTestResult> findByUserId(Long userId);
    List<UserTestResult> findByTestId(Long testId);

    @Query("SELECT AVG(r.score) FROM UserTestResult r WHERE r.test.id = :testId")
    Double findAverageScoreByTestId(@Param("testId") Long testId);
}
