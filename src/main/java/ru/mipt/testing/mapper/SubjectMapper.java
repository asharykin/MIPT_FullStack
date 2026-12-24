package ru.mipt.testing.mapper;

import org.springframework.stereotype.Component;
import ru.mipt.testing.dto.subject.SubjectRequest;
import ru.mipt.testing.dto.subject.SubjectResponse;
import ru.mipt.testing.entity.Subject;

@Component
public class SubjectMapper {

    public Subject toEntity(SubjectRequest request) {
        Subject subject = new Subject();
        subject.setName(request.getName().trim());
        return subject;
    }

    public SubjectResponse toResponse(Subject subject) {
        SubjectResponse response = new SubjectResponse();
        response.setId(subject.getId());
        response.setName(subject.getName());
        return response;
    }
}
