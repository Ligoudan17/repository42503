package com.exam.service;

import com.exam.entity.Answer;
import com.exam.entity.Question;
import com.exam.entity.Score;

import java.util.List;
import java.util.Map;

public interface ScoringService {
    
    int scoreObjectiveQuestion(Question question, Answer answer);
    
    void markAnswerForManualScoring(Answer answer);
    
    Score calculateStudentScore(String studentId, String examId, 
                                  List<Question> questions, 
                                  List<Answer> answers);
    
    List<Score> calculateAllScores(String examId, 
                                    List<Question> questions, 
                                    Map<String, List<Answer>> studentAnswers);
    
    void calculateRanks(List<Score> scores);
    
    double calculatePassRate(List<Score> scores, int passScore);
    
    boolean isObjectiveQuestion(Question.QuestionType type);
}