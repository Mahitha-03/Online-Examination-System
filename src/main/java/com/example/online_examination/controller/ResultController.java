package com.example.online_examination.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.online_examination.entity.ExamResult;
import com.example.online_examination.service.ExamResultService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class ResultController {

    private final ExamResultService examResultService;

    public ResultController(ExamResultService examResultService) {
        this.examResultService = examResultService;
    }

    @PostMapping("/results/submit/{examId}/{userId}")
    public ResponseEntity<ExamResult> submitExam(
            @PathVariable Long examId,
            @PathVariable Long userId,
            @RequestBody Map<String, String> selectedAnswers
    ) {
        return ResponseEntity.ok(
                examResultService.submitExam(examId, userId, selectedAnswers)
        );
    }

    @GetMapping("/my-results/{userId}")
    public ResponseEntity<List<ExamResult>> getResultsForUser(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(examResultService.getResultsForUser(userId));
    }

}
