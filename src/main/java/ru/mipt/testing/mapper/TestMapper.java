package ru.mipt.testing.mapper;

import org.springframework.stereotype.Component;
import ru.mipt.testing.dto.test.TestRequest;
import ru.mipt.testing.dto.test.TestResponse;
import ru.mipt.testing.entity.Subject;
import ru.mipt.testing.entity.Test;
import ru.mipt.testing.entity.User;

@Component
public class TestMapper {

    public Test toEntity(TestRequest request, Subject subject, User creator, String accessKey) {
        Test test = new Test();
        updateEntity(test, request, subject);
        test.setCreatedBy(creator);
        test.setAccessKey(accessKey);
        return test;
    }

    public void updateEntity(Test test, TestRequest request, Subject subject) {
        test.setSubject(subject);
        test.setName(request.getName());
        test.setPassScore(request.getPassScore());
        test.setStartTime(request.getStartTime());
        test.setEndTime(request.getEndTime());
        test.setDuration(request.getDuration());
    }

    public TestResponse toResponse(Test test) {
        TestResponse response = new TestResponse();
        response.setId(test.getId());
        response.setSubjectId(test.getSubject().getId());
        response.setName(test.getName());
        response.setPassScore(test.getPassScore());
        response.setStartTime(test.getStartTime());
        response.setEndTime(test.getEndTime());
        response.setDuration(test.getDuration());
        response.setAccessKey(test.getAccessKey());
        response.setCreatedBy(test.getCreatedBy().getId());
        return response;
    }
}
