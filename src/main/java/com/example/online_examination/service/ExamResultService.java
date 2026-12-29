package com.example.online_examination.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.online_examination.entity.ExamResult;
import com.example.online_examination.entity.Question;
import com.example.online_examination.repository.ExamRepository;
import com.example.online_examination.repository.ExamResultRepository;
import com.example.online_examination.repository.QuestionRepository;
import com.example.online_examination.repository.UserRepository;

@Service
public class ExamResultService {

    private final ExamRepository examRepository;
    private final ExamResultRepository examResultRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    public ExamResultService(
            ExamRepository examRepository,
            ExamResultRepository examResultRepository,
            QuestionRepository questionRepository,
            UserRepository userRepository
    ) {
        this.examRepository = examRepository;
        this.examResultRepository = examResultRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ExamResult submitExam(
            Long examId,
            Long userId,
            Map<String, String> selectedAnswers
    ) {
        if (!examRepository.existsById(examId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Exam not found");
        }
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        List<Question> questions = questionRepository.findByExamId(examId);
        if (questions.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This exam has no questions"
            );
        }

        Map<String, String> answers = selectedAnswers == null ? Map.of() : selectedAnswers;
        int score = 0;
        int answeredQuestions = 0;

        for (Question question : questions) {
            String selectedAnswer = answers.get(question.getId().toString());
            if (selectedAnswer == null || selectedAnswer.isBlank()) {
                continue;
            }

            answeredQuestions++;
            if (question.getCorrectAnswer() != null
                    && question.getCorrectAnswer().equalsIgnoreCase(selectedAnswer.trim())) {
                score++;
            }
        }

        ExamResult result = new ExamResult();
        result.setExamId(examId);
        result.setUserId(userId);
        result.setScore(score);
        result.setTotalQuestions(questions.size());
        result.setAnsweredQuestions(answeredQuestions);
        result.setSubmittedAt(LocalDateTime.now());

        return examResultRepository.save(result);
    }

    public List<ExamResult> getResultsForUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        return examResultRepository.findByUserIdOrderBySubmittedAtDesc(userId);
    }
}
