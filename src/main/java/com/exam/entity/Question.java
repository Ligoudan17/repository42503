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
public class Question {
    private String id;
    private String examId;
    private int questionNumber;
    private QuestionType type;
    private String content;
    private List<String> options;
    private String correctAnswer;
    private List<String> correctAnswers;
    private int score;
    private String knowledgePoint;
    private String difficultyLevel;
    private String explanation;
    
    public enum QuestionType {
        SINGLE_CHOICE,
        MULTIPLE_CHOICE,
        TRUE_FALSE,
        FILL_IN_BLANK,
        SHORT_ANSWER,
        ESSAY
    }
}