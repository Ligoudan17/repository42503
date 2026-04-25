package com.exam.service;

import com.exam.entity.*;
import com.exam.util.TestDataGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ScoringServiceTest {

    private ScoringService scoringService;
    private List<Question> questions;
    private User student;
    private Exam exam;

    @BeforeEach
    void setUp() {
        scoringService = new ScoringServiceImpl();
        questions = TestDataGenerator.createQuestions();
        student = TestDataGenerator.createStudent("student-1", "S0001", "测试学生", "class-1");
        exam = TestDataGenerator.createExam("exam-1", "Java基础考试", "Java");
    }

    @Test
    void testIsObjectiveQuestion() {
        assertTrue(scoringService.isObjectiveQuestion(Question.QuestionType.SINGLE_CHOICE));
        assertTrue(scoringService.isObjectiveQuestion(Question.QuestionType.MULTIPLE_CHOICE));
        assertTrue(scoringService.isObjectiveQuestion(Question.QuestionType.TRUE_FALSE));
        assertTrue(scoringService.isObjectiveQuestion(Question.QuestionType.FILL_IN_BLANK));
        assertFalse(scoringService.isObjectiveQuestion(Question.QuestionType.SHORT_ANSWER));
        assertFalse(scoringService.isObjectiveQuestion(Question.QuestionType.ESSAY));
    }

    @Test
    void testScoreSingleChoiceQuestion_Correct() {
        Question question = questions.get(0);
        Answer answer = Answer.builder()
                .questionId(question.getId())
                .textAnswer("B")
                .status(Answer.AnswerStatus.ANSWERED)
                .build();
        
        int score = scoringService.scoreObjectiveQuestion(question, answer);
        assertEquals(5, score);
    }

    @Test
    void testScoreSingleChoiceQuestion_Wrong() {
        Question question = questions.get(0);
        Answer answer = Answer.builder()
                .questionId(question.getId())
                .textAnswer("A")
                .status(Answer.AnswerStatus.ANSWERED)
                .build();
        
        int score = scoringService.scoreObjectiveQuestion(question, answer);
        assertEquals(0, score);
    }

    @Test
    void testScoreMultipleChoiceQuestion_Correct() {
        Question question = questions.get(2);
        Answer answer = Answer.builder()
                .questionId(question.getId())
                .selectedOptions(Arrays.asList("A", "B", "D"))
                .status(Answer.AnswerStatus.ANSWERED)
                .build();
        
        int score = scoringService.scoreObjectiveQuestion(question, answer);
        assertEquals(10, score);
    }

    @Test
    void testScoreMultipleChoiceQuestion_Partial() {
        Question question = questions.get(2);
        Answer answer = Answer.builder()
                .questionId(question.getId())
                .selectedOptions(Arrays.asList("A", "B"))
                .status(Answer.AnswerStatus.ANSWERED)
                .build();
        
        int score = scoringService.scoreObjectiveQuestion(question, answer);
        assertEquals(0, score);
    }

    @Test
    void testScoreTrueFalseQuestion_Correct() {
        Question question = questions.get(3);
        Answer answer = Answer.builder()
                .questionId(question.getId())
                .textAnswer("FALSE")
                .status(Answer.AnswerStatus.ANSWERED)
                .build();
        
        int score = scoringService.scoreObjectiveQuestion(question, answer);
        assertEquals(5, score);
    }

    @Test
    void testScoreFillInBlankQuestion_Correct() {
        Question question = questions.get(4);
        Answer answer = Answer.builder()
                .questionId(question.getId())
                .textAnswer("new")
                .status(Answer.AnswerStatus.ANSWERED)
                .build();
        
        int score = scoringService.scoreObjectiveQuestion(question, answer);
        assertEquals(5, score);
    }

    @Test
    void testScoreFillInBlankQuestion_CaseInsensitive() {
        Question question = questions.get(4);
        Answer answer = Answer.builder()
                .questionId(question.getId())
                .textAnswer("NEW")
                .status(Answer.AnswerStatus.ANSWERED)
                .build();
        
        int score = scoringService.scoreObjectiveQuestion(question, answer);
        assertEquals(0, score);
    }

    @Test
    void testCalculateStudentScore_AllCorrect() {
        List<Answer> answers = new ArrayList<>();
        
        for (Question question : questions) {
            Answer answer;
            if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE) {
                answer = Answer.builder()
                        .questionId(question.getId())
                        .selectedOptions(question.getCorrectAnswers())
                        .status(Answer.AnswerStatus.ANSWERED)
                        .build();
            } else if (question.getType() == Question.QuestionType.SHORT_ANSWER ||
                       question.getType() == Question.QuestionType.ESSAY) {
                answer = Answer.builder()
                        .questionId(question.getId())
                        .textAnswer("正确回答")
                        .status(Answer.AnswerStatus.MANUALLY_MARKED)
                        .obtainedScore(question.getScore())
                        .build();
            } else {
                answer = Answer.builder()
                        .questionId(question.getId())
                        .textAnswer(question.getCorrectAnswer())
                        .status(Answer.AnswerStatus.ANSWERED)
                        .build();
            }
            answers.add(answer);
        }
        
        Score score = scoringService.calculateStudentScore(
                student.getId(), exam.getId(), questions, answers);
        
        assertNotNull(score);
        assertEquals(100, score.getTotalScore());
        assertEquals(100, score.getObtainedScore());
        assertEquals(100.0, score.getPercentage(), 0.01);
        assertTrue(score.isPassed());
        assertEquals("A", score.getGrade());
    }

    @Test
    void testCalculateAllScores() {
        List<User> students = TestDataGenerator.createStudents(5, "class-1");
        Map<String, List<Answer>> studentAnswers = 
                TestDataGenerator.generateAllStudentAnswers(students, questions);
        
        List<Score> scores = scoringService.calculateAllScores(
                exam.getId(), questions, studentAnswers);
        
        assertNotNull(scores);
        assertEquals(5, scores.size());
        
        for (Score score : scores) {
            assertNotNull(score.getStudentId());
            assertTrue(score.getObtainedScore() >= 0);
            assertTrue(score.getObtainedScore() <= 100);
            assertTrue(score.getRank() >= 1);
            assertTrue(score.getRank() <= 5);
        }
    }

    @Test
    void testCalculateRanks() {
        List<Score> scores = new ArrayList<>();
        
        scores.add(Score.builder()
                .studentId("s1")
                .percentage(95.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s2")
                .percentage(95.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s3")
                .percentage(90.0)
                .build());
        
        scores.add(Score.builder()
                .studentId("s4")
                .percentage(85.0)
                .build());
        
        scoringService.calculateRanks(scores);
        
        assertEquals(1, scores.get(0).getRank());
        assertEquals(1, scores.get(1).getRank());
        assertEquals(3, scores.get(2).getRank());
        assertEquals(4, scores.get(3).getRank());
    }

    @Test
    void testCalculatePassRate() {
        List<Score> scores = new ArrayList<>();
        
        for (int i = 0; i < 10; i++) {
            scores.add(Score.builder()
                    .studentId("s" + i)
                    .obtainedScore(i < 7 ? 70 : 50)
                    .build());
        }
        
        double passRate = scoringService.calculatePassRate(scores, 60);
        
        assertEquals(70.0, passRate, 0.01);
    }

    @Test
    void testCalculatePassRate_AllPassed() {
        List<Score> scores = new ArrayList<>();
        
        for (int i = 0; i < 5; i++) {
            scores.add(Score.builder()
                    .studentId("s" + i)
                    .obtainedScore(80)
                    .build());
        }
        
        double passRate = scoringService.calculatePassRate(scores, 60);
        
        assertEquals(100.0, passRate, 0.01);
    }

    @Test
    void testCalculatePassRate_NonePassed() {
        List<Score> scores = new ArrayList<>();
        
        for (int i = 0; i < 5; i++) {
            scores.add(Score.builder()
                    .studentId("s" + i)
                    .obtainedScore(50)
                    .build());
        }
        
        double passRate = scoringService.calculatePassRate(scores, 60);
        
        assertEquals(0.0, passRate, 0.01);
    }

    @Test
    void testKnowledgePointScores() {
        List<Answer> answers = new ArrayList<>();
        
        for (Question question : questions) {
            Answer answer;
            if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE) {
                answer = Answer.builder()
                        .questionId(question.getId())
                        .selectedOptions(question.getCorrectAnswers())
                        .status(Answer.AnswerStatus.ANSWERED)
                        .build();
            } else if (question.getType() == Question.QuestionType.SHORT_ANSWER ||
                       question.getType() == Question.QuestionType.ESSAY) {
                answer = Answer.builder()
                        .questionId(question.getId())
                        .textAnswer("正确回答")
                        .status(Answer.AnswerStatus.MANUALLY_MARKED)
                        .obtainedScore(question.getScore())
                        .build();
            } else {
                answer = Answer.builder()
                        .questionId(question.getId())
                        .textAnswer(question.getCorrectAnswer())
                        .status(Answer.AnswerStatus.ANSWERED)
                        .build();
            }
            answers.add(answer);
        }
        
        Score score = scoringService.calculateStudentScore(
                student.getId(), exam.getId(), questions, answers);
        
        List<Score.KnowledgePointScore> kpScores = score.getKnowledgePointScores();
        
        assertNotNull(kpScores);
        assertFalse(kpScores.isEmpty());
        
        for (Score.KnowledgePointScore kp : kpScores) {
            assertEquals(kp.getTotalQuestions(), kp.getCorrectAnswers());
            assertEquals(100.0, kp.getAccuracy(), 0.01);
        }
    }
}