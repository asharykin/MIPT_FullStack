package ru.mipt.testing.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.mipt.testing.dto.subject.SubjectRequest;
import ru.mipt.testing.dto.subject.SubjectResponse;
import ru.mipt.testing.entity.Subject;
import ru.mipt.testing.mapper.SubjectMapper;
import ru.mipt.testing.repository.SubjectRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final SubjectMapper subjectMapper;

    @Transactional(readOnly = true)
    public List<SubjectResponse> getAllSubjects() {
        return subjectRepository.findAll().stream()
                .map(subjectMapper::toResponse)
                .toList();
    }

    @Transactional
    public SubjectResponse createSubject(SubjectRequest request) {
        if (subjectRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Предмет с таким названием уже существует");
        }
        Subject saved = subjectRepository.save(subjectMapper.toEntity(request));
        return subjectMapper.toResponse(saved);
    }

    @Transactional
    public SubjectResponse updateSubject(Long id, SubjectRequest request) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Предмет с id=" + id + " не найден"));
        subject.setName(request.getName().trim());
        return subjectMapper.toResponse(subjectRepository.save(subject));
    }

    @Transactional
    public void deleteSubject(Long id) {
        if (!subjectRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Предмет с id=" + id + " не найден");
        }
        subjectRepository.deleteById(id);
    }
}
