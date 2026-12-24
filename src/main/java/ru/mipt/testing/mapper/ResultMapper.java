package ru.mipt.testing.mapper;

import org.springframework.stereotype.Component;
import ru.mipt.testing.dto.result.UserTestResultResponse;
import ru.mipt.testing.entity.UserTestResult;

@Component
public class ResultMapper {

    public UserTestResultResponse toResponse(UserTestResult entity) {
        UserTestResultResponse response = new UserTestResultResponse();
        response.setId(entity.getId());
        response.setUserId(entity.getUser().getId());
        response.setTestId(entity.getTest().getId());
        response.setTestName(entity.getTest().getName());
        response.setScore(entity.getScore());
        response.setPassed(entity.getPassed());
        response.setCompletedAt(entity.getCompletedAt());
        return response;
    }
}
