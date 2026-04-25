package com.exam.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Score {
    private String id;
    private String examId;
    private String studentId;
    private String classId;
    private int totalScore;
    private int obtainedScore;
    private double percentage;
    private int rank;
    private String grade;
    private boolean passed;
    private int objectiveScore;
    private int subjectiveScore;
    private List<String> wrongQuestionIds;
    private List<KnowledgePointScore> knowledgePointScores;
    private java.time.LocalDateTime calculatedTime;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KnowledgePointScore {
        private String knowledgePoint;
        private int totalQuestions;
        private int correctAnswers;
        private int totalScore;
        private int obtainedScore;
        private double accuracy;
    }
}