package com.exam.service;

import com.exam.entity.Exam;
import com.exam.entity.Question;
import com.exam.entity.Score;
import com.exam.entity.User;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.property.HorizontalAlignment;
import com.itextpdf.layout.property.TextAlignment;
import com.itextpdf.layout.property.UnitValue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class ReportServiceImpl implements ReportService {

    private static final DateTimeFormatter DATE_FORMATTER = 
            DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm");

    @Override
    public byte[] generateStudentReportPDF(User student, Score score, 
                                             Exam exam, List<Question> questions,
                                             List<Question> wrongQuestions) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);
            
            addStudentReportHeader(document, exam, student);
            addStudentScoreOverview(document, score);
            addKnowledgePointAnalysis(document, score.getKnowledgePointScores());
            addWrongQuestionsAnalysis(document, wrongQuestions);
            
            document.close();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("生成学生PDF报告失败", e);
        }
    }

    @Override
    public byte[] generateStudentReportExcel(User student, Score score, 
                                               Exam exam, List<Question> questions,
                                               List<Question> wrongQuestions) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             Workbook workbook = new XSSFWorkbook()) {
            
            Sheet sheet = workbook.createSheet("学生成绩报告");
            
            createStudentReportHeader(sheet, workbook, exam, student);
            createScoreOverviewSection(sheet, workbook, score);
            createKnowledgePointSection(sheet, workbook, score.getKnowledgePointScores());
            createWrongQuestionsSection(sheet, workbook, wrongQuestions);
            
            for (int i = 0; i < 6; i++) {
                sheet.autoSizeColumn(i);
            }
            
            workbook.write(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("生成学生Excel报告失败", e);
        }
    }

    @Override
    public byte[] generateClassReportPDF(String classId, String className,
                                           Exam exam, List<Score> scores,
                                           List<Question> questions,
                                           Map<String, Object> analysis) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);
            
            addClassReportHeader(document, exam, className);
            addClassStatistics(document, analysis);
            addClassScoreDistribution(document, analysis);
            addClassKnowledgePointAnalysis(document, analysis);
            addTopAndBottomStudents(document, scores);
            
            document.close();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("生成班级PDF报告失败", e);
        }
    }

    @Override
    public byte[] generateClassReportExcel(String classId, String className,
                                             Exam exam, List<Score> scores,
                                             List<Question> questions,
                                             Map<String, Object> analysis) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             Workbook workbook = new XSSFWorkbook()) {
            
            Sheet sheet = workbook.createSheet("班级成绩报告");
            
            createClassReportHeader(sheet, workbook, exam, className);
            createClassStatisticsSection(sheet, workbook, analysis);
            createClassScoreDistributionSection(sheet, workbook, analysis);
            createClassKnowledgePointSection(sheet, workbook, analysis);
            createClassScoreListSection(sheet, workbook, scores);
            
            for (int i = 0; i < 8; i++) {
                sheet.autoSizeColumn(i);
            }
            
            workbook.write(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("生成班级Excel报告失败", e);
        }
    }

    @Override
    public byte[] generateBatchStudentReportsPDF(List<User> students, 
                                                   Map<String, Score> studentScores,
                                                   Exam exam, List<Question> questions,
                                                   Map<String, List<Question>> studentWrongQuestions) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);
            
            for (User student : students) {
                Score score = studentScores.get(student.getId());
                List<Question> wrongQuestions = studentWrongQuestions.get(student.getId());
                
                if (score != null) {
                    addStudentReportHeader(document, exam, student);
                    addStudentScoreOverview(document, score);
                    addKnowledgePointAnalysis(document, score.getKnowledgePointScores());
                    
                    if (wrongQuestions != null && !wrongQuestions.isEmpty()) {
                        addWrongQuestionsAnalysis(document, wrongQuestions);
                    }
                    
                    document.add(new AreaBreak());
                }
            }
            
            document.close();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("生成批量学生PDF报告失败", e);
        }
    }
    
    private void addStudentReportHeader(Document document, Exam exam, User student) {
        Paragraph title = new Paragraph("学生成绩报告")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER);
        document.add(title);
        
        document.add(new Paragraph("考试名称：" + exam.getName())
                .setFontSize(12)
                .setMarginTop(20));
        document.add(new Paragraph("考试科目：" + exam.getSubject()));
        document.add(new Paragraph("考试时间：" + 
                (exam.getStartTime() != null ? exam.getStartTime().format(DATE_FORMATTER) : "未设置")));
        document.add(new Paragraph("学生姓名：" + student.getName()));
        document.add(new Paragraph("学生学号：" + student.getUsername()));
    }
    
    private void addStudentScoreOverview(Document document, Score score) {
        document.add(new Paragraph("\n成绩概览")
                .setFontSize(14)
                .setBold()
                .setMarginTop(20));
        
        float[] pointColumnWidths = {150F, 150F};
        Table table = new Table(pointColumnWidths);
        
        addTableHeaderCell(table, "项目");
        addTableHeaderCell(table, "数值");
        
        addTableCell(table, "总分");
        addTableCell(table, score.getTotalScore() + "分");
        
        addTableCell(table, "得分");
        addTableCell(table, score.getObtainedScore() + "分");
        
        addTableCell(table, "得分率");
        addTableCell(table, String.format("%.2f%%", score.getPercentage()));
        
        addTableCell(table, "等级");
        addTableCell(table, score.getGrade());
        
        addTableCell(table, "排名");
        addTableCell(table, "第" + score.getRank() + "名");
        
        addTableCell(table, "是否通过");
        addTableCell(table, score.isPassed() ? "是" : "否");
        
        addTableCell(table, "客观题得分");
        addTableCell(table, score.getObjectiveScore() + "分");
        
        addTableCell(table, "主观题得分");
        addTableCell(table, score.getSubjectiveScore() + "分");
        
        document.add(table);
    }
    
    private void addKnowledgePointAnalysis(Document document, 
                                             List<Score.KnowledgePointScore> kpScores) {
        if (kpScores == null || kpScores.isEmpty()) {
            return;
        }
        
        document.add(new Paragraph("\n知识点分析")
                .setFontSize(14)
                .setBold()
                .setMarginTop(20));
        
        float[] pointColumnWidths = {150F, 100F, 100F, 100F, 100F};
        Table table = new Table(pointColumnWidths);
        
        addTableHeaderCell(table, "知识点");
        addTableHeaderCell(table, "总题数");
        addTableHeaderCell(table, "答对题数");
        addTableHeaderCell(table, "得分率");
        addTableHeaderCell(table, "掌握程度");
        
        for (Score.KnowledgePointScore kp : kpScores) {
            addTableCell(table, kp.getKnowledgePoint());
            addTableCell(table, String.valueOf(kp.getTotalQuestions()));
            addTableCell(table, String.valueOf(kp.getCorrectAnswers()));
            addTableCell(table, String.format("%.2f%%", kp.getAccuracy()));
            
            String mastery = kp.getAccuracy() >= 80 ? "优秀" : 
                            kp.getAccuracy() >= 60 ? "良好" : "需要加强";
            addTableCell(table, mastery);
        }
        
        document.add(table);
    }
    
    private void addWrongQuestionsAnalysis(Document document, List<Question> wrongQuestions) {
        if (wrongQuestions == null || wrongQuestions.isEmpty()) {
            return;
        }
        
        document.add(new Paragraph("\n错题分析")
                .setFontSize(14)
                .setBold()
                .setMarginTop(20));
        
        for (Question question : wrongQuestions) {
            document.add(new Paragraph("\n第" + question.getQuestionNumber() + "题")
                    .setBold());
            document.add(new Paragraph("题型：" + question.getType()));
            document.add(new Paragraph("知识点：" + 
                    (question.getKnowledgePoint() != null ? question.getKnowledgePoint() : "未分类")));
            document.add(new Paragraph("题目内容：" + question.getContent()));
            document.add(new Paragraph("正确答案：" + 
                    (question.getCorrectAnswer() != null ? question.getCorrectAnswer() : 
                     (question.getCorrectAnswers() != null ? String.join(", ", question.getCorrectAnswers()) : "未设置"))));
            
            if (question.getExplanation() != null && !question.getExplanation().isEmpty()) {
                document.add(new Paragraph("解析：" + question.getExplanation()));
            }
        }
    }
    
    private void addTableHeaderCell(Table table, String text) {
        Cell cell = new Cell()
                .add(new Paragraph(text))
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER);
        table.addHeaderCell(cell);
    }
    
    private void addTableCell(Table table, String text) {
        Cell cell = new Cell()
                .add(new Paragraph(text))
                .setTextAlignment(TextAlignment.CENTER);
        table.addCell(cell);
    }
    
    private void addClassReportHeader(Document document, Exam exam, String className) {
        Paragraph title = new Paragraph("班级成绩报告")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER);
        document.add(title);
        
        document.add(new Paragraph("班级：" + className)
                .setFontSize(12)
                .setMarginTop(20));
        document.add(new Paragraph("考试名称：" + exam.getName()));
        document.add(new Paragraph("考试科目：" + exam.getSubject()));
        document.add(new Paragraph("考试时间：" + 
                (exam.getStartTime() != null ? exam.getStartTime().format(DATE_FORMATTER) : "未设置")));
    }
    
    private void addClassStatistics(Document document, Map<String, Object> analysis) {
        document.add(new Paragraph("\n班级统计概览")
                .setFontSize(14)
                .setBold()
                .setMarginTop(20));
        
        float[] pointColumnWidths = {150F, 150F};
        Table table = new Table(pointColumnWidths);
        
        addTableHeaderCell(table, "统计项");
        addTableHeaderCell(table, "数值");
        
        addTableCell(table, "总人数");
        addTableCell(table, String.valueOf(analysis.get("totalStudents")));
        
        addTableCell(table, "平均分");
        addTableCell(table, String.format("%.2f%%", analysis.get("averageScore")));
        
        addTableCell(table, "中位数");
        addTableCell(table, String.format("%.2f%%", analysis.get("medianScore")));
        
        addTableCell(table, "标准差");
        addTableCell(table, String.format("%.2f", analysis.get("standardDeviation")));
        
        addTableCell(table, "最高分");
        addTableCell(table, String.format("%.2f%%", analysis.get("maxScore")));
        
        addTableCell(table, "最低分");
        addTableCell(table, String.format("%.2f%%", analysis.get("minScore")));
        
        addTableCell(table, "通过率");
        addTableCell(table, String.format("%.2f%%", analysis.get("passRate")));
        
        document.add(table);
    }
    
    private void addClassScoreDistribution(Document document, Map<String, Object> analysis) {
        @SuppressWarnings("unchecked")
        Map<String, Integer> distribution = (Map<String, Integer>) analysis.get("scoreDistribution");
        
        if (distribution == null || distribution.isEmpty()) {
            return;
        }
        
        document.add(new Paragraph("\n分数段分布")
                .setFontSize(14)
                .setBold()
                .setMarginTop(20));
        
        float[] pointColumnWidths = {150F, 150F};
        Table table = new Table(pointColumnWidths);
        
        addTableHeaderCell(table, "分数段");
        addTableHeaderCell(table, "人数");
        
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            addTableCell(table, entry.getKey());
            addTableCell(table, String.valueOf(entry.getValue()));
        }
        
        document.add(table);
    }
    
    private void addClassKnowledgePointAnalysis(Document document, Map<String, Object> analysis) {
        @SuppressWarnings("unchecked")
        Map<String, Score.KnowledgePointScore> kpAnalysis = 
                (Map<String, Score.KnowledgePointScore>) analysis.get("knowledgePointAnalysis");
        
        if (kpAnalysis == null || kpAnalysis.isEmpty()) {
            return;
        }
        
        document.add(new Paragraph("\n班级知识点分析")
                .setFontSize(14)
                .setBold()
                .setMarginTop(20));
        
        float[] pointColumnWidths = {150F, 100F, 100F, 100F, 100F};
        Table table = new Table(pointColumnWidths);
        
        addTableHeaderCell(table, "知识点");
        addTableHeaderCell(table, "总题数");
        addTableHeaderCell(table, "答对总题数");
        addTableHeaderCell(table, "平均正确率");
        addTableHeaderCell(table, "掌握程度");
        
        for (Score.KnowledgePointScore kp : kpAnalysis.values()) {
            addTableCell(table, kp.getKnowledgePoint());
            addTableCell(table, String.valueOf(kp.getTotalQuestions()));
            addTableCell(table, String.valueOf(kp.getCorrectAnswers()));
            addTableCell(table, String.format("%.2f%%", kp.getAccuracy()));
            
            String mastery = kp.getAccuracy() >= 80 ? "优秀" : 
                            kp.getAccuracy() >= 60 ? "良好" : "需要加强";
            addTableCell(table, mastery);
        }
        
        document.add(table);
    }
    
    private void addTopAndBottomStudents(Document document, List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return;
        }
        
        document.add(new Paragraph("\n成绩排名概况")
                .setFontSize(14)
                .setBold()
                .setMarginTop(20));
        
        document.add(new Paragraph("前5名："));
        for (int i = 0; i < Math.min(5, scores.size()); i++) {
            Score score = scores.get(i);
            document.add(new Paragraph((i + 1) + ". 学生ID: " + score.getStudentId() + 
                    " - " + score.getObtainedScore() + "分 (" + String.format("%.2f%%", score.getPercentage()) + ")"));
        }
        
        if (scores.size() > 5) {
            document.add(new Paragraph("\n后5名："));
            for (int i = Math.max(0, scores.size() - 5); i < scores.size(); i++) {
                Score score = scores.get(i);
                document.add(new Paragraph((i + 1) + ". 学生ID: " + score.getStudentId() + 
                        " - " + score.getObtainedScore() + "分 (" + String.format("%.2f%%", score.getPercentage()) + ")"));
            }
        }
    }
    
    private void createStudentReportHeader(Sheet sheet, Workbook workbook, Exam exam, User student) {
        Row row;
        Cell cell;
        CellStyle titleStyle = createTitleStyle(workbook);
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        row = sheet.createRow(0);
        cell = row.createCell(0);
        cell.setCellValue("学生成绩报告");
        cell.setCellStyle(titleStyle);
        
        int rowNum = 2;
        
        row = sheet.createRow(rowNum++);
        cell = row.createCell(0);
        cell.setCellValue("考试名称：");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(exam.getName());
        
        row = sheet.createRow(rowNum++);
        cell = row.createCell(0);
        cell.setCellValue("考试科目：");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(exam.getSubject());
        
        row = sheet.createRow(rowNum++);
        cell = row.createCell(0);
        cell.setCellValue("学生姓名：");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(student.getName());
        
        row = sheet.createRow(rowNum++);
        cell = row.createCell(0);
        cell.setCellValue("学生学号：");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(student.getUsername());
    }
    
    private void createScoreOverviewSection(Sheet sheet, Workbook workbook, Score score) {
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        int rowNum = sheet.getLastRowNum() + 2;
        
        Row row = sheet.createRow(rowNum++);
        Cell cell = row.createCell(0);
        cell.setCellValue("成绩概览");
        cell.setCellStyle(headerStyle);
        
        rowNum++;
        
        addExcelRow(sheet, rowNum++, "总分", score.getTotalScore() + "分");
        addExcelRow(sheet, rowNum++, "得分", score.getObtainedScore() + "分");
        addExcelRow(sheet, rowNum++, "得分率", String.format("%.2f%%", score.getPercentage()));
        addExcelRow(sheet, rowNum++, "等级", score.getGrade());
        addExcelRow(sheet, rowNum++, "排名", "第" + score.getRank() + "名");
        addExcelRow(sheet, rowNum++, "是否通过", score.isPassed() ? "是" : "否");
        addExcelRow(sheet, rowNum++, "客观题得分", score.getObjectiveScore() + "分");
        addExcelRow(sheet, rowNum++, "主观题得分", score.getSubjectiveScore() + "分");
    }
    
    private void createKnowledgePointSection(Sheet sheet, Workbook workbook, 
                                               List<Score.KnowledgePointScore> kpScores) {
        if (kpScores == null || kpScores.isEmpty()) {
            return;
        }
        
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        int rowNum = sheet.getLastRowNum() + 2;
        
        Row row = sheet.createRow(rowNum++);
        Cell cell = row.createCell(0);
        cell.setCellValue("知识点分析");
        cell.setCellStyle(headerStyle);
        
        rowNum++;
        
        row = sheet.createRow(rowNum++);
        int colNum = 0;
        row.createCell(colNum++).setCellValue("知识点");
        row.createCell(colNum++).setCellValue("总题数");
        row.createCell(colNum++).setCellValue("答对题数");
        row.createCell(colNum++).setCellValue("得分率");
        row.createCell(colNum++).setCellValue("掌握程度");
        
        for (Score.KnowledgePointScore kp : kpScores) {
            row = sheet.createRow(rowNum++);
            colNum = 0;
            row.createCell(colNum++).setCellValue(kp.getKnowledgePoint());
            row.createCell(colNum++).setCellValue(kp.getTotalQuestions());
            row.createCell(colNum++).setCellValue(kp.getCorrectAnswers());
            row.createCell(colNum++).setCellValue(String.format("%.2f%%", kp.getAccuracy()));
            
            String mastery = kp.getAccuracy() >= 80 ? "优秀" : 
                            kp.getAccuracy() >= 60 ? "良好" : "需要加强";
            row.createCell(colNum++).setCellValue(mastery);
        }
    }
    
    private void createWrongQuestionsSection(Sheet sheet, Workbook workbook, 
                                               List<Question> wrongQuestions) {
        if (wrongQuestions == null || wrongQuestions.isEmpty()) {
            return;
        }
        
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        int rowNum = sheet.getLastRowNum() + 2;
        
        Row row = sheet.createRow(rowNum++);
        Cell cell = row.createCell(0);
        cell.setCellValue("错题分析");
        cell.setCellStyle(headerStyle);
        
        for (Question question : wrongQuestions) {
            rowNum++;
            
            row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue("第" + question.getQuestionNumber() + "题");
            
            row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue("题型：" + question.getType());
            
            row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue("知识点：" + 
                    (question.getKnowledgePoint() != null ? question.getKnowledgePoint() : "未分类"));
            
            row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue("题目内容：" + question.getContent());
            
            String correctAnswer = question.getCorrectAnswer() != null ? question.getCorrectAnswer() :
                    (question.getCorrectAnswers() != null ? String.join(", ", question.getCorrectAnswers()) : "未设置");
            row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue("正确答案：" + correctAnswer);
            
            if (question.getExplanation() != null && !question.getExplanation().isEmpty()) {
                row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue("解析：" + question.getExplanation());
            }
        }
    }
    
    private void createClassReportHeader(Sheet sheet, Workbook workbook, Exam exam, String className) {
        Row row;
        Cell cell;
        CellStyle titleStyle = createTitleStyle(workbook);
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        row = sheet.createRow(0);
        cell = row.createCell(0);
        cell.setCellValue("班级成绩报告");
        cell.setCellStyle(titleStyle);
        
        int rowNum = 2;
        
        row = sheet.createRow(rowNum++);
        cell = row.createCell(0);
        cell.setCellValue("班级：");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(className);
        
        row = sheet.createRow(rowNum++);
        cell = row.createCell(0);
        cell.setCellValue("考试名称：");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(exam.getName());
        
        row = sheet.createRow(rowNum++);
        cell = row.createCell(0);
        cell.setCellValue("考试科目：");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(exam.getSubject());
    }
    
    private void createClassStatisticsSection(Sheet sheet, Workbook workbook, 
                                                Map<String, Object> analysis) {
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        int rowNum = sheet.getLastRowNum() + 2;
        
        Row row = sheet.createRow(rowNum++);
        Cell cell = row.createCell(0);
        cell.setCellValue("班级统计概览");
        cell.setCellStyle(headerStyle);
        
        rowNum++;
        
        addExcelRow(sheet, rowNum++, "总人数", String.valueOf(analysis.get("totalStudents")));
        addExcelRow(sheet, rowNum++, "平均分", String.format("%.2f%%", analysis.get("averageScore")));
        addExcelRow(sheet, rowNum++, "中位数", String.format("%.2f%%", analysis.get("medianScore")));
        addExcelRow(sheet, rowNum++, "标准差", String.format("%.2f", analysis.get("standardDeviation")));
        addExcelRow(sheet, rowNum++, "最高分", String.format("%.2f%%", analysis.get("maxScore")));
        addExcelRow(sheet, rowNum++, "最低分", String.format("%.2f%%", analysis.get("minScore")));
        addExcelRow(sheet, rowNum++, "通过率", String.format("%.2f%%", analysis.get("passRate")));
    }
    
    private void createClassScoreDistributionSection(Sheet sheet, Workbook workbook, 
                                                       Map<String, Object> analysis) {
        @SuppressWarnings("unchecked")
        Map<String, Integer> distribution = (Map<String, Integer>) analysis.get("scoreDistribution");
        
        if (distribution == null || distribution.isEmpty()) {
            return;
        }
        
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        int rowNum = sheet.getLastRowNum() + 2;
        
        Row row = sheet.createRow(rowNum++);
        Cell cell = row.createCell(0);
        cell.setCellValue("分数段分布");
        cell.setCellStyle(headerStyle);
        
        rowNum++;
        
        row = sheet.createRow(rowNum++);
        row.createCell(0).setCellValue("分数段");
        row.createCell(1).setCellValue("人数");
        
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue());
        }
    }
    
    private void createClassKnowledgePointSection(Sheet sheet, Workbook workbook, 
                                                    Map<String, Object> analysis) {
        @SuppressWarnings("unchecked")
        Map<String, Score.KnowledgePointScore> kpAnalysis = 
                (Map<String, Score.KnowledgePointScore>) analysis.get("knowledgePointAnalysis");
        
        if (kpAnalysis == null || kpAnalysis.isEmpty()) {
            return;
        }
        
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        int rowNum = sheet.getLastRowNum() + 2;
        
        Row row = sheet.createRow(rowNum++);
        Cell cell = row.createCell(0);
        cell.setCellValue("班级知识点分析");
        cell.setCellStyle(headerStyle);
        
        rowNum++;
        
        row = sheet.createRow(rowNum++);
        int colNum = 0;
        row.createCell(colNum++).setCellValue("知识点");
        row.createCell(colNum++).setCellValue("总题数");
        row.createCell(colNum++).setCellValue("答对总题数");
        row.createCell(colNum++).setCellValue("平均正确率");
        row.createCell(colNum++).setCellValue("掌握程度");
        
        for (Score.KnowledgePointScore kp : kpAnalysis.values()) {
            row = sheet.createRow(rowNum++);
            colNum = 0;
            row.createCell(colNum++).setCellValue(kp.getKnowledgePoint());
            row.createCell(colNum++).setCellValue(kp.getTotalQuestions());
            row.createCell(colNum++).setCellValue(kp.getCorrectAnswers());
            row.createCell(colNum++).setCellValue(String.format("%.2f%%", kp.getAccuracy()));
            
            String mastery = kp.getAccuracy() >= 80 ? "优秀" : 
                            kp.getAccuracy() >= 60 ? "良好" : "需要加强";
            row.createCell(colNum++).setCellValue(mastery);
        }
    }
    
    private void createClassScoreListSection(Sheet sheet, Workbook workbook, List<Score> scores) {
        if (scores == null || scores.isEmpty()) {
            return;
        }
        
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        int rowNum = sheet.getLastRowNum() + 2;
        
        Row row = sheet.createRow(rowNum++);
        Cell cell = row.createCell(0);
        cell.setCellValue("成绩列表");
        cell.setCellStyle(headerStyle);
        
        rowNum++;
        
        row = sheet.createRow(rowNum++);
        int colNum = 0;
        row.createCell(colNum++).setCellValue("排名");
        row.createCell(colNum++).setCellValue("学生ID");
        row.createCell(colNum++).setCellValue("得分");
        row.createCell(colNum++).setCellValue("得分率");
        row.createCell(colNum++).setCellValue("等级");
        row.createCell(colNum++).setCellValue("是否通过");
        row.createCell(colNum++).setCellValue("客观题得分");
        row.createCell(colNum++).setCellValue("主观题得分");
        
        for (Score score : scores) {
            row = sheet.createRow(rowNum++);
            colNum = 0;
            row.createCell(colNum++).setCellValue(score.getRank());
            row.createCell(colNum++).setCellValue(score.getStudentId());
            row.createCell(colNum++).setCellValue(score.getObtainedScore());
            row.createCell(colNum++).setCellValue(String.format("%.2f%%", score.getPercentage()));
            row.createCell(colNum++).setCellValue(score.getGrade());
            row.createCell(colNum++).setCellValue(score.isPassed() ? "是" : "否");
            row.createCell(colNum++).setCellValue(score.getObjectiveScore());
            row.createCell(colNum++).setCellValue(score.getSubjectiveScore());
        }
    }
    
    private void addExcelRow(Sheet sheet, int rowNum, String label, String value) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(label + "：");
        row.createCell(1).setCellValue(value);
    }
    
    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }
    
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }
}