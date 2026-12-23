package ru.mipt.testing.dto.result;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TestStatisticsResponse {
    private Long testId;
    private Integer totalAttempts;
    private Double averageScore;
    private Double passRatePercent;
}
