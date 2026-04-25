package com.exam.service;

import com.exam.entity.Score;

import java.util.List;
import java.util.Map;

public interface AnalysisService {
    
    double calculateAverage(List<Score> scores);
    
    double calculateMedian(List<Score> scores);
    
    double calculateStandardDeviation(List<Score> scores);
    
    double calculateVariance(List<Score> scores);
    
    double calculateMaxScore(List<Score> scores);
    
    double calculateMinScore(List<Score> scores);
    
    Map<String, Integer> calculateScoreDistribution(List<Score> scores);
    
    Map<String, Double> calculateClassStatistics(List<Score> scores, 
                                                   Map<String, String> studentClassMap);
    
    Map<String, Double> compareExams(List<Score> currentExamScores, 
                                      List<Score> previousExamScores);
    
    Map<String, Score.KnowledgePointScore> calculateKnowledgePointAnalysis(
            List<Score> scores);
    
    Map<String, Object> generateCompleteAnalysis(String examId, 
                                                   List<Score> scores,
                                                   Map<String, String> studentClassMap);
}