package com.exam.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Exam {
    private String id;
    private String name;
    private String subject;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int durationMinutes;
    private String teacherId;
    private List<String> classIds;
    private List<String> questionIds;
    private int totalScore;
    private ExamStatus status;
    
    public enum ExamStatus {
        DRAFT,
        PUBLISHED,
        ONGOING,
        COMPLETED,
        ARCHIVED
    }
}