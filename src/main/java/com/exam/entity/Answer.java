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
public class Answer {
    private String id;
    private String examId;
    private String studentId;
    private String questionId;
    private AnswerType type;
    private String textAnswer;
    private List<String> selectedOptions;
    private AnswerStatus status;
    private int obtainedScore;
    private String feedback;
    private String manualMarkerId;
    private java.time.LocalDateTime markedTime;
    
    public enum AnswerType {
        TEXT,
        OPTION
    }
    
    public enum AnswerStatus {
        NOT_ANSWERED,
        ANSWERED,
        AUTO_MARKED,
        MANUALLY_MARKED,
        REVIEWED
    }
}