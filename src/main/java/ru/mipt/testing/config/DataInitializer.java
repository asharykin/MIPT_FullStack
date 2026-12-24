package ru.mipt.testing.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.mipt.testing.entity.*;
import ru.mipt.testing.repository.*;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final TestRepository testRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (subjectRepository.count() > 0) {
            return;
        }

        User admin = userRepository.findByUsername("admin").orElseGet(() -> {
            User u = new User();
            u.setUsername("admin");
            u.setEmail("admin@mipt.ru");
            u.setPassword(passwordEncoder.encode("admin123"));
            u.setRole("ROLE_ADMIN");
            return userRepository.save(u);
        });

        Subject subject = new Subject();
        subject.setName("Java-разработка");
        subject = subjectRepository.save(subject);

        Test test = new Test();
        test.setSubject(subject);
        test.setName("Основы Java и Spring Boot");
        test.setPassScore(6);
        test.setStartTime(LocalDateTime.now().minusDays(1));
        test.setEndTime(LocalDateTime.now().plusYears(1));
        test.setDuration(15);
        test.setAccessKey("JAVA2026");
        test.setCreatedBy(admin);
        test = testRepository.save(test);

        Question q1 = createQuestion(test, "Какой модификатор доступа делает поле видимым только внутри того же класса?", 2, "SINGLE_CHOICE");
        createAnswer(q1, "public", false);
        createAnswer(q1, "protected", false);
        createAnswer(q1, "private", true);
        createAnswer(q1, "default", false);

        Question q2 = createQuestion(test, "Какая стандартная коллекция в Java не допускает хранения дубликатов?", 2, "SINGLE_CHOICE");
        createAnswer(q2, "ArrayList", false);
        createAnswer(q2, "LinkedList", false);
        createAnswer(q2, "HashSet", true);
        createAnswer(q2, "Vector", false);

        Question q3 = createQuestion(test, "Выберите все примитивные типы данных в Java:", 2, "MULTIPLE_CHOICE");
        createAnswer(q3, "int", true);
        createAnswer(q3, "String", false);
        createAnswer(q3, "boolean", true);
        createAnswer(q3, "Integer", false);

        Question q4 = createQuestion(test, "Какие аннотации Spring используются для создания REST-контроллера и обработки HTTP GET-запросов?", 2, "MULTIPLE_CHOICE");
        createAnswer(q4, "@RestController", true);
        createAnswer(q4, "@Entity", false);
        createAnswer(q4, "@GetMapping", true);
        createAnswer(q4, "@Repository", false);

        Question q5 = createQuestion(test, "Напишите ключевое слово Java, используемое для наследования одного класса от другого:", 2, "TEXT_RESPONSE");
        createAnswer(q5, "extends", true);
    }

    private Question createQuestion(Test test, String text, int score, String type) {
        Question q = new Question();
        q.setTest(test);
        q.setText(text);
        q.setScore(score);
        q.setType(type);
        return questionRepository.save(q);
    }

    private void createAnswer(Question question, String text, boolean isCorrect) {
        Answer a = new Answer();
        a.setQuestion(question);
        a.setText(text);
        a.setIsCorrect(isCorrect);
        answerRepository.save(a);
    }
}
