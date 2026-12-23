package ru.mipt.testing.dto.result;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class UserTestResultResponse {
    private Long id;
    private Long userId;
    private Long testId;
    private String testName;
    private Integer score;
    private Boolean passed;
    private LocalDateTime completedAt;
}
