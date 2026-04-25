package com.exam.service;

import com.exam.entity.Answer;
import com.exam.entity.Question;
import com.exam.entity.Score;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class ScoringServiceImpl implements ScoringService {

    @Override
    public int scoreObjectiveQuestion(Question question, Answer answer) {
        if (!isObjectiveQuestion(question.getType())) {
            return 0;
        }
        
        if (answer.getStatus() == Answer.AnswerStatus.NOT_ANSWERED) {
            return 0;
        }
        
        boolean isCorrect = false;
        
        switch (question.getType()) {
            case SINGLE_CHOICE:
            case TRUE_FALSE:
                isCorrect = Objects.equals(answer.getTextAnswer(), question.getCorrectAnswer());
                break;
                
            case MULTIPLE_CHOICE:
                List<String> studentAnswers = answer.getSelectedOptions();
                List<String> correctAnswers = question.getCorrectAnswers();
                isCorrect = studentAnswers != null && correctAnswers != null &&
                        studentAnswers.size() == correctAnswers.size() &&
                        new HashSet<>(studentAnswers).containsAll(correctAnswers);
                break;
                
            case FILL_IN_BLANK:
                isCorrect = Objects.equals(
                        answer.getTextAnswer() != null ? answer.getTextAnswer().trim() : "",
                        question.getCorrectAnswer() != null ? question.getCorrectAnswer().trim() : ""
                );
                break;
                
            default:
                return 0;
        }
        
        return isCorrect ? question.getScore() : 0;
    }

    @Override
    public void markAnswerForManualScoring(Answer answer) {
        answer.setStatus(Answer.AnswerStatus.ANSWERED);
        answer.setObtainedScore(0);
    }

    @Override
    public Score calculateStudentScore(String studentId, String examId, 
                                         List<Question> questions, 
                                         List<Answer> answers) {
        Map<String, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));
        
        Map<String, Answer> answerMap = answers.stream()
                .collect(Collectors.toMap(Answer::getQuestionId, a -> a));
        
        int totalScore = 0;
        int objectiveScore = 0;
        int subjectiveScore = 0;
        List<String> wrongQuestionIds = new ArrayList<>();
        Map<String, Score.KnowledgePointScore> knowledgePointMap = new HashMap<>();
        
        for (Question question : questions) {
            totalScore += question.getScore();
            
            Answer answer = answerMap.get(question.getId());
            if (answer == null) {
                answer = Answer.builder()
                        .questionId(question.getId())
                        .status(Answer.AnswerStatus.NOT_ANSWERED)
                        .build();
            }
            
            int obtainedScore = 0;
            
            if (isObjectiveQuestion(question.getType())) {
                obtainedScore = scoreObjectiveQuestion(question, answer);
                objectiveScore += obtainedScore;
                
                answer.setStatus(Answer.AnswerStatus.AUTO_MARKED);
                answer.setObtainedScore(obtainedScore);
            } else {
                if (answer.getStatus() == Answer.AnswerStatus.MANUALLY_MARKED ||
                    answer.getStatus() == Answer.AnswerStatus.REVIEWED) {
                    obtainedScore = answer.getObtainedScore();
                } else {
                    markAnswerForManualScoring(answer);
                }
                subjectiveScore += obtainedScore;
            }
            
            if (obtainedScore < question.getScore()) {
                wrongQuestionIds.add(question.getId());
            }
            
            updateKnowledgePointScore(knowledgePointMap, question, obtainedScore);
        }
        
        int totalObtained = objectiveScore + subjectiveScore;
        double percentage = totalScore > 0 ? (double) totalObtained / totalScore * 100 : 0;
        String grade = calculateGrade(percentage);
        boolean passed = percentage >= 60;
        
        return Score.builder()
                .examId(examId)
                .studentId(studentId)
                .totalScore(totalScore)
                .obtainedScore(totalObtained)
                .percentage(percentage)
                .grade(grade)
                .passed(passed)
                .objectiveScore(objectiveScore)
                .subjectiveScore(subjectiveScore)
                .wrongQuestionIds(wrongQuestionIds)
                .knowledgePointScores(new ArrayList<>(knowledgePointMap.values()))
                .calculatedTime(LocalDateTime.now())
                .build();
    }

    @Override
    public List<Score> calculateAllScores(String examId, 
                                           List<Question> questions, 
                                           Map<String, List<Answer>> studentAnswers) {
        List<Score> scores = new ArrayList<>();
        
        for (Map.Entry<String, List<Answer>> entry : studentAnswers.entrySet()) {
            String studentId = entry.getKey();
            List<Answer> answers = entry.getValue();
            
            Score score = calculateStudentScore(studentId, examId, questions, answers);
            scores.add(score);
        }
        
        calculateRanks(scores);
        
        return scores;
    }

    @Override
    public void calculateRanks(List<Score> scores) {
        scores.sort((s1, s2) -> Double.compare(s2.getPercentage(), s1.getPercentage()));
        
        int rank = 1;
        double prevPercentage = -1;
        
        for (int i = 0; i < scores.size(); i++) {
            Score score = scores.get(i);
            double currentPercentage = score.getPercentage();
            
            if (i > 0 && currentPercentage != prevPercentage) {
                rank = i + 1;
            }
            
            score.setRank(rank);
            prevPercentage = currentPercentage;
        }
    }

    @Override
    public double calculatePassRate(List<Score> scores, int passScore) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        
        long passedCount = scores.stream()
                .filter(s -> s.getObtainedScore() >= passScore)
                .count();
        
        return (double) passedCount / scores.size() * 100;
    }

    @Override
    public boolean isObjectiveQuestion(Question.QuestionType type) {
        return type == Question.QuestionType.SINGLE_CHOICE ||
               type == Question.QuestionType.MULTIPLE_CHOICE ||
               type == Question.QuestionType.TRUE_FALSE ||
               type == Question.QuestionType.FILL_IN_BLANK;
    }
    
    private void updateKnowledgePointScore(Map<String, Score.KnowledgePointScore> map,
                                            Question question, int obtainedScore) {
        String knowledgePoint = question.getKnowledgePoint();
        if (knowledgePoint == null || knowledgePoint.isEmpty()) {
            knowledgePoint = "未分类";
        }
        
        Score.KnowledgePointScore kpScore = map.computeIfAbsent(knowledgePoint, 
                k -> Score.KnowledgePointScore.builder()
                        .knowledgePoint(k)
                        .totalQuestions(0)
                        .correctAnswers(0)
                        .totalScore(0)
                        .obtainedScore(0)
                        .build());
        
        kpScore.setTotalQuestions(kpScore.getTotalQuestions() + 1);
        kpScore.setTotalScore(kpScore.getTotalScore() + question.getScore());
        kpScore.setObtainedScore(kpScore.getObtainedScore() + obtainedScore);
        
        if (obtainedScore == question.getScore()) {
            kpScore.setCorrectAnswers(kpScore.getCorrectAnswers() + 1);
        }
        
        if (kpScore.getTotalQuestions() > 0) {
            kpScore.setAccuracy((double) kpScore.getCorrectAnswers() / kpScore.getTotalQuestions() * 100);
        }
    }
    
    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A";
        if (percentage >= 80) return "B";
        if (percentage >= 70) return "C";
        if (percentage >= 60) return "D";
        return "F";
    }
}