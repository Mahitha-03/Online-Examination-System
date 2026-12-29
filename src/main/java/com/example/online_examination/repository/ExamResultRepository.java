package com.example.online_examination.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.online_examination.entity.ExamResult;

public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {

    List<ExamResult> findByUserIdOrderBySubmittedAtDesc(Long userId);
}
