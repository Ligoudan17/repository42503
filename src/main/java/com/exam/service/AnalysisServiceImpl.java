package com.exam.service;

import com.exam.entity.Score;

import java.util.*;
import java.util.stream.Collectors;

public class AnalysisServiceImpl implements AnalysisService {

    @Override
    public double calculateAverage(List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        return scores.stream()
                .mapToDouble(Score::getPercentage)
                .average()
                .orElse(0.0);
    }

    @Override
    public double calculateMedian(List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        
        List<Double> percentages = scores.stream()
                .map(Score::getPercentage)
                .sorted()
                .collect(Collectors.toList());
        
        int n = percentages.size();
        if (n % 2 == 1) {
            return percentages.get(n / 2);
        } else {
            return (percentages.get(n / 2 - 1) + percentages.get(n / 2)) / 2.0;
        }
    }

    @Override
    public double calculateStandardDeviation(List<Score> scores) {
        return Math.sqrt(calculateVariance(scores));
    }

    @Override
    public double calculateVariance(List<Score> scores) {
        if (scores == null || scores.size() < 2) {
            return 0.0;
        }
        
        double average = calculateAverage(scores);
        return scores.stream()
                .mapToDouble(score -> Math.pow(score.getPercentage() - average, 2))
                .sum() / scores.size();
    }

    @Override
    public double calculateMaxScore(List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        return scores.stream()
                .mapToDouble(Score::getPercentage)
                .max()
                .orElse(0.0);
    }

    @Override
    public double calculateMinScore(List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        return scores.stream()
                .mapToDouble(Score::getPercentage)
                .min()
                .orElse(0.0);
    }

    @Override
    public Map<String, Integer> calculateScoreDistribution(List<Score> scores) {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        distribution.put("90-100", 0);
        distribution.put("80-89", 0);
        distribution.put("70-79", 0);
        distribution.put("60-69", 0);
        distribution.put("0-59", 0);
        
        if (scores == null || scores.isEmpty()) {
            return distribution;
        }
        
        for (Score score : scores) {
            double percentage = score.getPercentage();
            if (percentage >= 90) {
                distribution.put("90-100", distribution.get("90-100") + 1);
            } else if (percentage >= 80) {
                distribution.put("80-89", distribution.get("80-89") + 1);
            } else if (percentage >= 70) {
                distribution.put("70-79", distribution.get("70-79") + 1);
            } else if (percentage >= 60) {
                distribution.put("60-69", distribution.get("60-69") + 1);
            } else {
                distribution.put("0-59", distribution.get("0-59") + 1);
            }
        }
        
        return distribution;
    }

    @Override
    public Map<String, Double> calculateClassStatistics(List<Score> scores, 
                                                          Map<String, String> studentClassMap) {
        if (scores == null || scores.isEmpty() || studentClassMap == null) {
            return new HashMap<>();
        }
        
        Map<String, List<Score>> classScoresMap = new HashMap<>();
        
        for (Score score : scores) {
            String classId = studentClassMap.get(score.getStudentId());
            if (classId != null) {
                classScoresMap.computeIfAbsent(classId, k -> new ArrayList<>()).add(score);
            }
        }
        
        Map<String, Double> classAverages = new HashMap<>();
        for (Map.Entry<String, List<Score>> entry : classScoresMap.entrySet()) {
            classAverages.put(entry.getKey(), calculateAverage(entry.getValue()));
        }
        
        return classAverages;
    }

    @Override
    public Map<String, Double> compareExams(List<Score> currentExamScores, 
                                              List<Score> previousExamScores) {
        Map<String, Double> comparison = new HashMap<>();
        
        double currentAvg = calculateAverage(currentExamScores);
        double previousAvg = calculateAverage(previousExamScores);
        
        comparison.put("currentAverage", currentAvg);
        comparison.put("previousAverage", previousAvg);
        comparison.put("averageDifference", currentAvg - previousAvg);
        comparison.put("averageChangePercentage", 
                previousAvg > 0 ? (currentAvg - previousAvg) / previousAvg * 100 : 0.0);
        
        double currentPassRate = calculatePassRate(currentExamScores);
        double previousPassRate = calculatePassRate(previousExamScores);
        
        comparison.put("currentPassRate", currentPassRate);
        comparison.put("previousPassRate", previousPassRate);
        comparison.put("passRateDifference", currentPassRate - previousPassRate);
        
        return comparison;
    }

    @Override
    public Map<String, Score.KnowledgePointScore> calculateKnowledgePointAnalysis(
            List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return new HashMap<>();
        }
        
        Map<String, Score.KnowledgePointScore> aggregated = new HashMap<>();
        
        for (Score score : scores) {
            List<Score.KnowledgePointScore> kpScores = score.getKnowledgePointScores();
            if (kpScores != null) {
                for (Score.KnowledgePointScore kpScore : kpScores) {
                    String kp = kpScore.getKnowledgePoint();
                    Score.KnowledgePointScore existing = aggregated.get(kp);
                    
                    if (existing == null) {
                        existing = Score.KnowledgePointScore.builder()
                                .knowledgePoint(kp)
                                .totalQuestions(0)
                                .correctAnswers(0)
                                .totalScore(0)
                                .obtainedScore(0)
                                .build();
                        aggregated.put(kp, existing);
                    }
                    
                    existing.setTotalQuestions(existing.getTotalQuestions() + kpScore.getTotalQuestions());
                    existing.setCorrectAnswers(existing.getCorrectAnswers() + kpScore.getCorrectAnswers());
                    existing.setTotalScore(existing.getTotalScore() + kpScore.getTotalScore());
                    existing.setObtainedScore(existing.getObtainedScore() + kpScore.getObtainedScore());
                    
                    if (existing.getTotalQuestions() > 0) {
                        existing.setAccuracy((double) existing.getCorrectAnswers() / existing.getTotalQuestions() * 100);
                    }
                }
            }
        }
        
        return aggregated;
    }

    @Override
    public Map<String, Object> generateCompleteAnalysis(String examId, 
                                                          List<Score> scores,
                                                          Map<String, String> studentClassMap) {
        Map<String, Object> analysis = new LinkedHashMap<>();
        
        analysis.put("examId", examId);
        analysis.put("totalStudents", scores != null ? scores.size() : 0);
        
        if (scores != null && !scores.isEmpty()) {
            analysis.put("averageScore", calculateAverage(scores));
            analysis.put("medianScore", calculateMedian(scores));
            analysis.put("standardDeviation", calculateStandardDeviation(scores));
            analysis.put("variance", calculateVariance(scores));
            analysis.put("maxScore", calculateMaxScore(scores));
            analysis.put("minScore", calculateMinScore(scores));
            analysis.put("passRate", calculatePassRate(scores));
            analysis.put("scoreDistribution", calculateScoreDistribution(scores));
            
            if (studentClassMap != null && !studentClassMap.isEmpty()) {
                analysis.put("classStatistics", calculateClassStatistics(scores, studentClassMap));
            }
            
            analysis.put("knowledgePointAnalysis", calculateKnowledgePointAnalysis(scores));
        }
        
        return analysis;
    }
    
    private double calculatePassRate(List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        
        long passedCount = scores.stream()
                .filter(Score::isPassed)
                .count();
        
        return (double) passedCount / scores.size() * 100;
    }
}