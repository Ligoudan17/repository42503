package com.exam.service;

import com.exam.entity.Exam;
import com.exam.entity.Question;
import com.exam.entity.Score;
import com.exam.entity.User;

import java.util.List;
import java.util.Map;

public interface ReportService {
    
    byte[] generateStudentReportPDF(User student, Score score, 
                                      Exam exam, List<Question> questions,
                                      List<Question> wrongQuestions);
    
    byte[] generateStudentReportExcel(User student, Score score, 
                                        Exam exam, List<Question> questions,
                                        List<Question> wrongQuestions);
    
    byte[] generateClassReportPDF(String classId, String className,
                                    Exam exam, List<Score> scores,
                                    List<Question> questions,
                                    Map<String, Object> analysis);
    
    byte[] generateClassReportExcel(String classId, String className,
                                      Exam exam, List<Score> scores,
                                      List<Question> questions,
                                      Map<String, Object> analysis);
    
    byte[] generateBatchStudentReportsPDF(List<User> students, 
                                            Map<String, Score> studentScores,
                                            Exam exam, List<Question> questions,
                                            Map<String, List<Question>> studentWrongQuestions);
}