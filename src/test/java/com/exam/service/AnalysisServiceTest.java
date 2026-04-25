package com.exam.service;

import com.exam.entity.*;
import com.exam.util.TestDataGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class AnalysisServiceTest {

    private AnalysisService analysisService;
    private ScoringService scoringService;
    private List<Question> questions;
    private Exam exam;

    @BeforeEach
    void setUp() {
        analysisService = new AnalysisServiceImpl();
        scoringService = new ScoringServiceImpl();
        questions = TestDataGenerator.createQuestions();
        exam = TestDataGenerator.createExam("exam-1", "Java基础考试", "Java");
    }

    @Test
    void testCalculateAverage() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder()
                .studentId("s1")
                .percentage(90.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s2")
                .percentage(80.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s3")
                .percentage(70.0)
                .build());
        
        double average = analysisService.calculateAverage(scores);
        
        assertEquals(80.0, average, 0.01);
    }

    @Test
    void testCalculateAverage_EmptyList() {
        List<Score> scores = new ArrayList<>();
        
        double average = analysisService.calculateAverage(scores);
        
        assertEquals(0.0, average, 0.01);
    }

    @Test
    void testCalculateMedian_OddCount() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder()
                .studentId("s1")
                .percentage(60.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s2")
                .percentage(70.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s3")
                .percentage(80.0)
                .build());
        
        double median = analysisService.calculateMedian(scores);
        
        assertEquals(70.0, median, 0.01);
    }

    @Test
    void testCalculateMedian_EvenCount() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder()
                .studentId("s1")
                .percentage(60.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s2")
                .percentage(70.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s3")
                .percentage(80.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s4")
                .percentage(90.0)
                .build());
        
        double median = analysisService.calculateMedian(scores);
        
        assertEquals(75.0, median, 0.01);
    }

    @Test
    void testCalculateStandardDeviation() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder()
                .studentId("s1")
                .percentage(90.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s2")
                .percentage(80.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s3")
                .percentage(70.0)
                .build());
        
        double stdDev = analysisService.calculateStandardDeviation(scores);
        
        assertEquals(Math.sqrt(100.0), stdDev, 0.01);
    }

    @Test
    void testCalculateVariance() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder()
                .studentId("s1")
                .percentage(90.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s2")
                .percentage(80.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s3")
                .percentage(70.0)
                .build());
        
        double variance = analysisService.calculateVariance(scores);
        
        assertEquals(100.0, variance, 0.01);
    }
    
    @Test
    void testCalculateVariance_InsufficientData() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder()
                .studentId("s1")
                .percentage(90.0)
                .build());
        
        double variance = analysisService.calculateVariance(scores);
        
        assertEquals(0.0, variance, 0.01);
    }

    @Test
    void testCalculateMaxScore() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder()
                .studentId("s1")
                .percentage(60.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s2")
                .percentage(90.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s3")
                .percentage(75.0)
                .build());
        
        double max = analysisService.calculateMaxScore(scores);
        
        assertEquals(90.0, max, 0.01);
    }

    @Test
    void testCalculateMinScore() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder()
                .studentId("s1")
                .percentage(60.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s2")
                .percentage(90.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s3")
                .percentage(75.0)
                .build());
        
        double min = analysisService.calculateMinScore(scores);
        
        assertEquals(60.0, min, 0.01);
    }

    @Test
    void testCalculateScoreDistribution() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder().studentId("s1").percentage(95.0).build());
        scores.add(Score.builder().studentId("s2").percentage(85.0).build());
        scores.add(Score.builder().studentId("s3").percentage(75.0).build());
        scores.add(Score.builder().studentId("s4").percentage(65.0).build());
        scores.add(Score.builder().studentId("s5").percentage(55.0).build());
        scores.add(Score.builder().studentId("s6").percentage(92.0).build());
        scores.add(Score.builder().studentId("s7").percentage(88.0).build());
        scores.add(Score.builder().studentId("s8").percentage(72.0).build());
        
        Map<String, Integer> distribution = analysisService.calculateScoreDistribution(scores);
        
        assertNotNull(distribution);
        assertEquals(2, distribution.get("90-100"));
        assertEquals(2, distribution.get("80-89"));
        assertEquals(2, distribution.get("70-79"));
        assertEquals(1, distribution.get("60-69"));
        assertEquals(1, distribution.get("0-59"));
    }

    @Test
    void testCompareExams() {
        List<Score> currentScores = new ArrayList<>();
        currentScores.add(Score.builder().studentId("s1").percentage(85.0).passed(true).build());
        currentScores.add(Score.builder().studentId("s2").percentage(75.0).passed(true).build());
        currentScores.add(Score.builder().studentId("s3").percentage(90.0).passed(true).build());
        
        List<Score> previousScores = new ArrayList<>();
        previousScores.add(Score.builder().studentId("s1").percentage(75.0).passed(true).build());
        previousScores.add(Score.builder().studentId("s2").percentage(65.0).passed(true).build());
        previousScores.add(Score.builder().studentId("s3").percentage(80.0).passed(true).build());
        
        Map<String, Double> comparison = analysisService.compareExams(currentScores, previousScores);
        
        assertNotNull(comparison);
        assertEquals(83.33, comparison.get("currentAverage"), 0.1);
        assertEquals(73.33, comparison.get("previousAverage"), 0.1);
        assertEquals(10.0, comparison.get("averageDifference"), 0.1);
    }

    @Test
    void testGenerateCompleteAnalysis() {
        List<User> students = TestDataGenerator.createStudents(10, "class-1");
        Map<String, List<Answer>> studentAnswers = 
                TestDataGenerator.generateAllStudentAnswers(students, questions);
        
        List<Score> scores = scoringService.calculateAllScores(
                exam.getId(), questions, studentAnswers);
        
        Map<String, String> studentClassMap = 
                TestDataGenerator.createStudentClassMap(students, "class-1");
        
        Map<String, Object> analysis = analysisService.generateCompleteAnalysis(
                exam.getId(), scores, studentClassMap);
        
        assertNotNull(analysis);
        assertEquals(exam.getId(), analysis.get("examId"));
        assertEquals(10, analysis.get("totalStudents"));
        assertNotNull(analysis.get("averageScore"));
        assertNotNull(analysis.get("medianScore"));
        assertNotNull(analysis.get("standardDeviation"));
        assertNotNull(analysis.get("variance"));
        assertNotNull(analysis.get("maxScore"));
        assertNotNull(analysis.get("minScore"));
        assertNotNull(analysis.get("passRate"));
        assertNotNull(analysis.get("scoreDistribution"));
        assertNotNull(analysis.get("knowledgePointAnalysis"));
    }

    @Test
    void testGenerateCompleteAnalysis_EmptyScores() {
        List<Score> scores = new ArrayList<>();
        
        Map<String, Object> analysis = analysisService.generateCompleteAnalysis(
                exam.getId(), scores, new HashMap<>());
        
        assertNotNull(analysis);
        assertEquals(exam.getId(), analysis.get("examId"));
        assertEquals(0, analysis.get("totalStudents"));
    }

    @Test
    void testCalculateClassStatistics() {
        List<Score> scores = new ArrayList<>();
        Map<String, String> studentClassMap = new HashMap<>();
        
        scores.add(Score.builder().studentId("s1").percentage(90.0).build());
        scores.add(Score.builder().studentId("s2").percentage(80.0).build());
        scores.add(Score.builder().studentId("s3").percentage(70.0).build());
        scores.add(Score.builder().studentId("s4").percentage(60.0).build());
        
        studentClassMap.put("s1", "class-1");
        studentClassMap.put("s2", "class-1");
        studentClassMap.put("s3", "class-2");
        studentClassMap.put("s4", "class-2");
        
        Map<String, Double> classStats = analysisService.calculateClassStatistics(scores, studentClassMap);
        
        assertNotNull(classStats);
        assertEquals(2, classStats.size());
        assertEquals(85.0, classStats.get("class-1"), 0.01);
        assertEquals(65.0, classStats.get("class-2"), 0.01);
    }
    
    @Test
    void testCalculateAverage_WithNullElements() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder().studentId("s1").percentage(90.0).build());
        scores.add(null);
        scores.add(Score.builder().studentId("s2").percentage(80.0).build());
        scores.add(null);
        scores.add(Score.builder().studentId("s3").percentage(70.0).build());
        
        double average = analysisService.calculateAverage(scores);
        
        assertEquals(80.0, average, 0.01);
    }
    
    @Test
    void testCalculateMedian_WithNullElements() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder().studentId("s1").percentage(90.0).build());
        scores.add(null);
        scores.add(Score.builder().studentId("s2").percentage(80.0).build());
        scores.add(null);
        scores.add(Score.builder().studentId("s3").percentage(70.0).build());
        
        double median = analysisService.calculateMedian(scores);
        
        assertEquals(80.0, median, 0.01);
    }
    
    @Test
    void testCalculateVariance_WithNullElements() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder().studentId("s1").percentage(90.0).build());
        scores.add(null);
        scores.add(Score.builder().studentId("s2").percentage(80.0).build());
        scores.add(null);
        scores.add(Score.builder().studentId("s3").percentage(70.0).build());
        
        double variance = analysisService.calculateVariance(scores);
        
        assertEquals(100.0, variance, 0.01);
    }
    
    @Test
    void testCalculateScoreDistribution_WithNullElements() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder().studentId("s1").percentage(95.0).build());
        scores.add(null);
        scores.add(Score.builder().studentId("s2").percentage(85.0).build());
        scores.add(null);
        scores.add(Score.builder().studentId("s3").percentage(55.0).build());
        
        Map<String, Integer> distribution = analysisService.calculateScoreDistribution(scores);
        
        assertNotNull(distribution);
        assertEquals(1, distribution.get("90-100"));
        assertEquals(1, distribution.get("80-89"));
        assertEquals(0, distribution.get("70-79"));
        assertEquals(0, distribution.get("60-69"));
        assertEquals(1, distribution.get("0-59"));
    }
    
    @Test
    void testCalculateScoreDistribution_AllNullElements() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(null);
        scores.add(null);
        scores.add(null);
        
        Map<String, Integer> distribution = analysisService.calculateScoreDistribution(scores);
        
        assertNotNull(distribution);
        assertEquals(0, distribution.get("90-100"));
        assertEquals(0, distribution.get("80-89"));
        assertEquals(0, distribution.get("70-79"));
        assertEquals(0, distribution.get("60-69"));
        assertEquals(0, distribution.get("0-59"));
    }
    
    @Test
    void testCustomScoreRanges() {
        AnalysisServiceImpl serviceImpl = (AnalysisServiceImpl) analysisService;
        
        List<AnalysisServiceImpl.ScoreRange> customRanges = Arrays.asList(
                new AnalysisServiceImpl.ScoreRange(85, 100, "优秀"),
                new AnalysisServiceImpl.ScoreRange(70, 84, "良好"),
                new AnalysisServiceImpl.ScoreRange(60, 69, "及格"),
                new AnalysisServiceImpl.ScoreRange(0, 59, "不及格")
        );
        
        List<Score> scores = new ArrayList<>();
        scores.add(Score.builder().studentId("s1").percentage(95.0).build());
        scores.add(Score.builder().studentId("s2").percentage(85.0).build());
        scores.add(Score.builder().studentId("s3").percentage(75.0).build());
        scores.add(Score.builder().studentId("s4").percentage(65.0).build());
        scores.add(Score.builder().studentId("s5").percentage(55.0).build());
        
        Map<String, Integer> distribution = serviceImpl.calculateScoreDistribution(scores, customRanges);
        
        assertNotNull(distribution);
        assertEquals(2, distribution.get("优秀"));
        assertEquals(1, distribution.get("良好"));
        assertEquals(1, distribution.get("及格"));
        assertEquals(1, distribution.get("不及格"));
    }
}