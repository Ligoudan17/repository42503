package com.exam.util;

import com.exam.entity.*;

import java.time.LocalDateTime;
import java.util.*;

public class TestDataGenerator {
    
    private static final Random random = new Random();
    
    public static User createStudent(String id, String username, String name, String classId) {
        return User.builder()
                .id(id)
                .username(username)
                .name(name)
                .role(User.UserRole.STUDENT)
                .classId(classId)
                .examIds(new ArrayList<>())
                .build();
    }
    
    public static List<User> createStudents(int count, String classId) {
        List<User> students = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            students.add(createStudent(
                    "student-" + i,
                    "S" + String.format("%04d", i),
                    "学生" + i,
                    classId
            ));
        }
        return students;
    }
    
    public static Exam createExam(String id, String name, String subject) {
        return Exam.builder()
                .id(id)
                .name(name)
                .subject(subject)
                .startTime(LocalDateTime.now().minusDays(1))
                .endTime(LocalDateTime.now())
                .durationMinutes(120)
                .teacherId("teacher-1")
                .classIds(Arrays.asList("class-1"))
                .questionIds(new ArrayList<>())
                .totalScore(100)
                .status(Exam.ExamStatus.COMPLETED)
                .build();
    }
    
    public static List<Question> createQuestions() {
        List<Question> questions = new ArrayList<>();
        
        questions.add(Question.builder()
                .id("q1")
                .examId("exam-1")
                .questionNumber(1)
                .type(Question.QuestionType.SINGLE_CHOICE)
                .content("Java中，以下哪个不是基本数据类型？")
                .options(Arrays.asList("int", "String", "boolean", "double"))
                .correctAnswer("B")
                .score(5)
                .knowledgePoint("Java基础")
                .difficultyLevel("简单")
                .explanation("String是Java中的引用类型，不是基本数据类型。")
                .build());
        
        questions.add(Question.builder()
                .id("q2")
                .examId("exam-1")
                .questionNumber(2)
                .type(Question.QuestionType.SINGLE_CHOICE)
                .content("Java中，哪个关键字用于定义类？")
                .options(Arrays.asList("function", "class", "struct", "module"))
                .correctAnswer("B")
                .score(5)
                .knowledgePoint("Java基础")
                .difficultyLevel("简单")
                .explanation("class关键字用于定义Java类。")
                .build());
        
        questions.add(Question.builder()
                .id("q3")
                .examId("exam-1")
                .questionNumber(3)
                .type(Question.QuestionType.MULTIPLE_CHOICE)
                .content("以下哪些是Java中的访问修饰符？（多选）")
                .options(Arrays.asList("public", "private", "static", "protected"))
                .correctAnswers(Arrays.asList("A", "B", "D"))
                .score(10)
                .knowledgePoint("Java基础")
                .difficultyLevel("中等")
                .explanation("public、private、protected是访问修饰符，static是静态修饰符。")
                .build());
        
        questions.add(Question.builder()
                .id("q4")
                .examId("exam-1")
                .questionNumber(4)
                .type(Question.QuestionType.TRUE_FALSE)
                .content("Java中，接口可以包含具体方法的实现。")
                .correctAnswer("FALSE")
                .score(5)
                .knowledgePoint("面向对象")
                .difficultyLevel("中等")
                .explanation("Java 8之前接口只能包含抽象方法，Java 8开始可以包含默认方法和静态方法。")
                .build());
        
        questions.add(Question.builder()
                .id("q5")
                .examId("exam-1")
                .questionNumber(5)
                .type(Question.QuestionType.FILL_IN_BLANK)
                .content("Java中，用于创建对象的关键字是______。")
                .correctAnswer("new")
                .score(5)
                .knowledgePoint("Java基础")
                .difficultyLevel("简单")
                .explanation("new关键字用于在Java中创建对象实例。")
                .build());
        
        questions.add(Question.builder()
                .id("q6")
                .examId("exam-1")
                .questionNumber(6)
                .type(Question.QuestionType.SHORT_ANSWER)
                .content("请简述Java中继承的概念及其作用。")
                .score(15)
                .knowledgePoint("面向对象")
                .difficultyLevel("中等")
                .explanation("继承是面向对象编程的重要特性，允许子类继承父类的属性和方法，实现代码复用和多态。")
                .build());
        
        questions.add(Question.builder()
                .id("q7")
                .examId("exam-1")
                .questionNumber(7)
                .type(Question.QuestionType.SINGLE_CHOICE)
                .content("Java中，ArrayList的底层数据结构是？")
                .options(Arrays.asList("链表", "数组", "树", "哈希表"))
                .correctAnswer("B")
                .score(5)
                .knowledgePoint("集合框架")
                .difficultyLevel("简单")
                .explanation("ArrayList的底层是基于动态数组实现的。")
                .build());
        
        questions.add(Question.builder()
                .id("q8")
                .examId("exam-1")
                .questionNumber(8)
                .type(Question.QuestionType.SINGLE_CHOICE)
                .content("Java中，HashMap和Hashtable的主要区别是？")
                .options(Arrays.asList("HashMap线程安全", "Hashtable允许null键", "HashMap线程不安全", "两者无区别"))
                .correctAnswer("C")
                .score(5)
                .knowledgePoint("集合框架")
                .difficultyLevel("中等")
                .explanation("HashMap是线程不安全的，而Hashtable是线程安全的。HashMap允许null键和null值，而Hashtable不允许。")
                .build());
        
        questions.add(Question.builder()
                .id("q9")
                .examId("exam-1")
                .questionNumber(9)
                .type(Question.QuestionType.MULTIPLE_CHOICE)
                .content("以下哪些是Java中的异常类型？（多选）")
                .options(Arrays.asList("IOException", "SQLException", "Error", "Exception"))
                .correctAnswers(Arrays.asList("A", "B", "C", "D"))
                .score(10)
                .knowledgePoint("异常处理")
                .difficultyLevel("中等")
                .explanation("IOException和SQLException是检查型异常，Error和Exception是顶级异常类。")
                .build());
        
        questions.add(Question.builder()
                .id("q10")
                .examId("exam-1")
                .questionNumber(10)
                .type(Question.QuestionType.ESSAY)
                .content("请详细描述Java中的多线程机制，包括线程的创建方式、生命周期管理以及同步机制。")
                .score(30)
                .knowledgePoint("多线程")
                .difficultyLevel("困难")
                .explanation("本题考查对Java多线程机制的深入理解，包括Thread类、Runnable接口、Callable接口、线程生命周期、synchronized关键字、Lock接口等内容。")
                .build());
        
        return questions;
    }
    
    public static Answer createAnswer(String studentId, Question question, 
                                        Answer.AnswerType type, String textAnswer,
                                        List<String> selectedOptions, int obtainedScore) {
        return Answer.builder()
                .id("answer-" + UUID.randomUUID())
                .examId(question.getExamId())
                .studentId(studentId)
                .questionId(question.getId())
                .type(type)
                .textAnswer(textAnswer)
                .selectedOptions(selectedOptions)
                .status(obtainedScore >= 0 ? Answer.AnswerStatus.AUTO_MARKED : Answer.AnswerStatus.ANSWERED)
                .obtainedScore(Math.max(0, obtainedScore))
                .build();
    }
    
    public static List<Answer> generateRandomAnswers(String studentId, List<Question> questions) {
        List<Answer> answers = new ArrayList<>();
        
        for (Question question : questions) {
            Answer.AnswerType type = question.getType() == Question.QuestionType.MULTIPLE_CHOICE 
                    ? Answer.AnswerType.OPTION 
                    : Answer.AnswerType.TEXT;
            
            String textAnswer = null;
            List<String> selectedOptions = null;
            int obtainedScore = -1;
            
            boolean isCorrect = random.nextDouble() > 0.3;
            
            switch (question.getType()) {
                case SINGLE_CHOICE:
                case TRUE_FALSE:
                    if (isCorrect) {
                        textAnswer = question.getCorrectAnswer();
                        obtainedScore = question.getScore();
                    } else {
                        List<String> options = question.getOptions();
                        if (options != null && !options.isEmpty()) {
                            do {
                                int index = random.nextInt(options.size());
                                textAnswer = String.valueOf((char) ('A' + index));
                            } while (textAnswer.equals(question.getCorrectAnswer()));
                        }
                        obtainedScore = 0;
                    }
                    break;
                    
                case MULTIPLE_CHOICE:
                    if (isCorrect) {
                        selectedOptions = new ArrayList<>(question.getCorrectAnswers());
                        obtainedScore = question.getScore();
                    } else {
                        List<String> options = Arrays.asList("A", "B", "C", "D");
                        selectedOptions = new ArrayList<>();
                        int count = random.nextInt(3) + 1;
                        for (int i = 0; i < count; i++) {
                            String opt;
                            do {
                                opt = options.get(random.nextInt(options.size()));
                            } while (selectedOptions.contains(opt));
                            selectedOptions.add(opt);
                        }
                        obtainedScore = 0;
                    }
                    break;
                    
                case FILL_IN_BLANK:
                    if (isCorrect) {
                        textAnswer = question.getCorrectAnswer();
                        obtainedScore = question.getScore();
                    } else {
                        textAnswer = "错误答案";
                        obtainedScore = 0;
                    }
                    break;
                    
                case SHORT_ANSWER:
                case ESSAY:
                    textAnswer = "学生回答内容";
                    if (isCorrect) {
                        obtainedScore = (int) (question.getScore() * 0.8);
                    } else {
                        obtainedScore = (int) (question.getScore() * 0.4);
                    }
                    break;
            }
            
            Answer answer = createAnswer(studentId, question, type, textAnswer, selectedOptions, obtainedScore);
            answers.add(answer);
        }
        
        return answers;
    }
    
    public static Map<String, List<Answer>> generateAllStudentAnswers(List<User> students, 
                                                                         List<Question> questions) {
        Map<String, List<Answer>> studentAnswers = new HashMap<>();
        
        for (User student : students) {
            List<Answer> answers = generateRandomAnswers(student.getId(), questions);
            studentAnswers.put(student.getId(), answers);
        }
        
        return studentAnswers;
    }
    
    public static Map<String, String> createStudentClassMap(List<User> students, String classId) {
        Map<String, String> map = new HashMap<>();
        for (User student : students) {
            map.put(student.getId(), classId);
        }
        return map;
    }
}