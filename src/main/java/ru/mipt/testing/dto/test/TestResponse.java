package ru.mipt.testing.dto.test;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class TestResponse {
    private Long id;
    private Long subjectId;
    private String name;
    private Integer passScore;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration;
    private String accessKey;
    private Long createdBy;
}
