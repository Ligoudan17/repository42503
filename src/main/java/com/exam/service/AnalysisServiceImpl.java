package com.exam.service;

import com.exam.entity.Score;

import java.util.*;
import java.util.stream.Collectors;

public class AnalysisServiceImpl implements AnalysisService {

    private static final List<ScoreRange> DEFAULT_SCORE_RANGES = Arrays.asList(
            new ScoreRange(90, 100, "90-100"),
            new ScoreRange(80, 89, "80-89"),
            new ScoreRange(70, 79, "70-79"),
            new ScoreRange(60, 69, "60-69"),
            new ScoreRange(0, 59, "0-59")
    );

    @Override
    public double calculateAverage(List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        
        List<Score> validScores = filterValidScores(scores);
        if (validScores.isEmpty()) {
            return 0.0;
        }
        
        return validScores.stream()
                .mapToDouble(Score::getPercentage)
                .average()
                .orElse(0.0);
    }

    @Override
    public double calculateMedian(List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        
        List<Score> validScores = filterValidScores(scores);
        if (validScores.isEmpty()) {
            return 0.0;
        }
        
        List<Double> percentages = validScores.stream()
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
        
        List<Score> validScores = filterValidScores(scores);
        if (validScores.size() < 2) {
            return 0.0;
        }
        
        double average = calculateAverage(validScores);
        double sumOfSquares = validScores.stream()
                .mapToDouble(score -> Math.pow(score.getPercentage() - average, 2))
                .sum();
        
        return sumOfSquares / (validScores.size() - 1);
    }

    @Override
    public double calculateMaxScore(List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        
        List<Score> validScores = filterValidScores(scores);
        if (validScores.isEmpty()) {
            return 0.0;
        }
        
        return validScores.stream()
                .mapToDouble(Score::getPercentage)
                .max()
                .orElse(0.0);
    }

    @Override
    public double calculateMinScore(List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        
        List<Score> validScores = filterValidScores(scores);
        if (validScores.isEmpty()) {
            return 0.0;
        }
        
        return validScores.stream()
                .mapToDouble(Score::getPercentage)
                .min()
                .orElse(0.0);
    }

    @Override
    public Map<String, Integer> calculateScoreDistribution(List<Score> scores) {
        return calculateScoreDistribution(scores, DEFAULT_SCORE_RANGES);
    }
    
    public Map<String, Integer> calculateScoreDistribution(List<Score> scores, 
                                                             List<ScoreRange> scoreRanges) {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        
        if (scoreRanges != null) {
            for (ScoreRange range : scoreRanges) {
                distribution.put(range.getLabel(), 0);
            }
        }
        
        if (scores == null || scores.isEmpty()) {
            return distribution;
        }
        
        List<Score> validScores = filterValidScores(scores);
        
        for (Score score : validScores) {
            double percentage = score.getPercentage();
            
            if (scoreRanges != null) {
                for (ScoreRange range : scoreRanges) {
                    if (percentage >= range.getMin() && percentage <= range.getMax()) {
                        distribution.put(range.getLabel(), distribution.get(range.getLabel()) + 1);
                        break;
                    }
                }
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
        
        List<Score> validScores = filterValidScores(scores);
        Map<String, List<Score>> classScoresMap = new HashMap<>();
        
        for (Score score : validScores) {
            if (score.getStudentId() != null) {
                String classId = studentClassMap.get(score.getStudentId());
                if (classId != null) {
                    classScoresMap.computeIfAbsent(classId, k -> new ArrayList<>()).add(score);
                }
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
        
        List<Score> validScores = filterValidScores(scores);
        Map<String, Score.KnowledgePointScore> aggregated = new HashMap<>();
        
        for (Score score : validScores) {
            List<Score.KnowledgePointScore> kpScores = score.getKnowledgePointScores();
            if (kpScores != null) {
                for (Score.KnowledgePointScore kpScore : kpScores) {
                    if (kpScore != null && kpScore.getKnowledgePoint() != null) {
                        String kp = kpScore.getKnowledgePoint();
                        Score.KnowledgePointScore existing = aggregated.get(kp);
                        
                        if (existing == null) {
                            existing = Score.KnowledgePointScore.builder()
                                    .knowledgePoint(kp)
                                    .totalQuestions(0)
                                    .correctAnswers(0)
                                    .totalScore(0)
                                    .obtainedScore(0)
                                    .accuracy(0.0)
                                    .build();
                            aggregated.put(kp, existing);
                        }
                        
                        existing.setTotalQuestions(existing.getTotalQuestions() + 
                                (kpScore.getTotalQuestions() > 0 ? kpScore.getTotalQuestions() : 0));
                        existing.setCorrectAnswers(existing.getCorrectAnswers() + 
                                (kpScore.getCorrectAnswers() > 0 ? kpScore.getCorrectAnswers() : 0));
                        existing.setTotalScore(existing.getTotalScore() + 
                                (kpScore.getTotalScore() > 0 ? kpScore.getTotalScore() : 0));
                        existing.setObtainedScore(existing.getObtainedScore() + 
                                (kpScore.getObtainedScore() > 0 ? kpScore.getObtainedScore() : 0));
                    }
                }
            }
        }
        
        for (Score.KnowledgePointScore kp : aggregated.values()) {
            if (kp.getTotalQuestions() > 0) {
                kp.setAccuracy((double) kp.getCorrectAnswers() / kp.getTotalQuestions() * 100);
            } else {
                kp.setAccuracy(0.0);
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
        
        List<Score> validScores = filterValidScores(scores);
        
        if (validScores != null && !validScores.isEmpty()) {
            analysis.put("averageScore", calculateAverage(validScores));
            analysis.put("medianScore", calculateMedian(validScores));
            analysis.put("standardDeviation", calculateStandardDeviation(validScores));
            analysis.put("variance", calculateVariance(validScores));
            analysis.put("maxScore", calculateMaxScore(validScores));
            analysis.put("minScore", calculateMinScore(validScores));
            analysis.put("passRate", calculatePassRate(validScores));
            analysis.put("scoreDistribution", calculateScoreDistribution(validScores));
            
            if (studentClassMap != null && !studentClassMap.isEmpty()) {
                analysis.put("classStatistics", calculateClassStatistics(validScores, studentClassMap));
            }
            
            analysis.put("knowledgePointAnalysis", calculateKnowledgePointAnalysis(validScores));
        }
        
        return analysis;
    }
    
    private double calculatePassRate(List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        
        List<Score> validScores = filterValidScores(scores);
        if (validScores.isEmpty()) {
            return 0.0;
        }
        
        long passedCount = validScores.stream()
                .filter(Objects::nonNull)
                .filter(Score::isPassed)
                .count();
        
        return (double) passedCount / validScores.size() * 100;
    }
    
    private List<Score> filterValidScores(List<Score> scores) {
        if (scores == null) {
            return new ArrayList<>();
        }
        
        return scores.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    
    public static class ScoreRange {
        private final int min;
        private final int max;
        private final String label;
        
        public ScoreRange(int min, int max, String label) {
            this.min = min;
            this.max = max;
            this.label = label;
        }
        
        public int getMin() {
            return min;
        }
        
        public int getMax() {
            return max;
        }
        
        public String getLabel() {
            return label;
        }
    }
}