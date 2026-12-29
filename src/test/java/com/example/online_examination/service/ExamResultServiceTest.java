package com.example.online_examination.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.online_examination.entity.ExamResult;
import com.example.online_examination.entity.Question;
import com.example.online_examination.repository.ExamRepository;
import com.example.online_examination.repository.ExamResultRepository;
import com.example.online_examination.repository.QuestionRepository;
import com.example.online_examination.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ExamResultServiceTest {

    @Mock
    private ExamRepository examRepository;

    @Mock
    private ExamResultRepository examResultRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ExamResultService examResultService;

    @Test
    void submitExamScoresOnlyQuestionsBelongingToTheExam() {
        Question firstQuestion = question(10L, "A");
        Question secondQuestion = question(11L, "B");
        when(examRepository.existsById(1L)).thenReturn(true);
        when(userRepository.existsById(2L)).thenReturn(true);
        when(questionRepository.findByExamId(1L))
                .thenReturn(List.of(firstQuestion, secondQuestion));
        when(examResultRepository.save(any(ExamResult.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ExamResult result = examResultService.submitExam(
                1L,
                2L,
                Map.of("10", "A", "11", "C", "999", "A")
        );

        assertEquals(1L, result.getExamId());
        assertEquals(2L, result.getUserId());
        assertEquals(1, result.getScore());
        assertEquals(2, result.getTotalQuestions());
        assertEquals(2, result.getAnsweredQuestions());
        assertNotNull(result.getSubmittedAt());
    }

    private Question question(Long id, String correctAnswer) {
        Question question = new Question();
        question.setId(id);
        question.setCorrectAnswer(correctAnswer);
        return question;
    }
}
