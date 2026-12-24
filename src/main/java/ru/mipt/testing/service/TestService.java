package ru.mipt.testing.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.mipt.testing.dto.test.TestRequest;
import ru.mipt.testing.dto.test.TestResponse;
import ru.mipt.testing.entity.Subject;
import ru.mipt.testing.entity.Test;
import ru.mipt.testing.entity.User;
import ru.mipt.testing.mapper.TestMapper;
import ru.mipt.testing.repository.SubjectRepository;
import ru.mipt.testing.repository.TestRepository;
import ru.mipt.testing.repository.UserRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TestService {

    private final TestRepository testRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;
    private final TestMapper testMapper;

    @Transactional(readOnly = true)
    public List<TestResponse> getAllTests() {
        return testRepository.findAll().stream()
                .map(testMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TestResponse getTestByAccessKey(String accessKey) {
        Test test = testRepository.findByAccessKey(accessKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест с таким ключом доступа не найден"));
        return testMapper.toResponse(test);
    }

    @Transactional(readOnly = true)
    public TestResponse getTestById(Long id) {
        Test test = testRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест с id=" + id + " не найден"));
        return testMapper.toResponse(test);
    }

    @Transactional
    public TestResponse createTest(TestRequest request, String creatorUsername) {
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Время окончания теста не может быть раньше времени начала");
        }

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Предмет не найден"));

        User creator = userRepository.findByUsername(creatorUsername)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        Test test = testMapper.toEntity(request, subject, creator, generateUniqueAccessKey());
        return testMapper.toResponse(testRepository.save(test));
    }

    @Transactional
    public TestResponse updateTest(Long id, TestRequest request) {
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Время окончания теста не может быть раньше времени начала");
        }

        Test test = testRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест с id=" + id + " не найден"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Предмет не найден"));

        testMapper.updateEntity(test, request, subject);
        return testMapper.toResponse(testRepository.save(test));
    }

    @Transactional
    public void deleteTest(Long id) {
        if (!testRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Тест с id=" + id + " не найден");
        }
        testRepository.deleteById(id);
    }

    private String generateUniqueAccessKey() {
        String key;
        do {
            key = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (testRepository.existsByAccessKey(key));
        return key;
    }
}
