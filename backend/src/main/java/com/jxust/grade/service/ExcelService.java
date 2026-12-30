package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.Score;
import com.jxust.grade.entity.Student;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.mapper.ScoreMapper;
import com.jxust.grade.mapper.StatMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Excel 导出服务（Apache POI）
 */
@Service
public class ExcelService {

    private final TeachingClassMapper teachingClassMapper;
    private final ScoreMapper scoreMapper;
    private final StudentMapper studentMapper;
    private final StatMapper statMapper;

    public ExcelService(TeachingClassMapper teachingClassMapper, ScoreMapper scoreMapper,
                        StudentMapper studentMapper, StatMapper statMapper) {
        this.teachingClassMapper = teachingClassMapper;
        this.scoreMapper = scoreMapper;
        this.studentMapper = studentMapper;
        this.statMapper = statMapper;
    }

    /**
     * 导出教学班成绩单
     */
    public byte[] exportTeachingClass(Long teachingClassId) throws IOException {
        TeachingClass tc = teachingClassMapper.findById(teachingClassId);
        if (tc == null) {
            throw new BusinessException("教学班不存在");
        }
        List<Score> scores = scoreMapper.selectByTeachingClass(teachingClassId);

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("成绩表");
            CellStyle titleStyle = titleStyle(workbook);
            CellStyle headerStyle = headerStyle(workbook);
            CellStyle bodyStyle = bodyStyle(workbook);

            Row title = sheet.createRow(0);
            Cell titleCell = title.createCell(0);
            titleCell.setCellValue(tc.getCourseName() + " 成绩登记表（" + tc.getSemesterName() + "）");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 8));
            title.setHeightInPoints(28);

            Row info = sheet.createRow(1);
            info.createCell(0).setCellValue("教学班：" + tc.getClassCode());
            info.createCell(2).setCellValue("任课教师：" + tc.getTeacherName());
            info.createCell(4).setCellValue("授课班级：" + tc.getClassName());
            info.createCell(6).setCellValue("课程性质：" + tc.getCourseType());

            String[] headers = {"序号", "学号", "姓名", "平时成绩", "期末成绩", "总评成绩", "绩点", "状态", "备注"};
            Row header = sheet.createRow(2);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 3;
            int no = 1;
            for (Score score : scores) {
                Row row = sheet.createRow(rowIndex++);
                setCell(row, 0, String.valueOf(no++), bodyStyle);
                setCell(row, 1, score.getStudentNo(), bodyStyle);
                setCell(row, 2, score.getStudentName(), bodyStyle);
                setCell(row, 3, format(score.getUsualScore()), bodyStyle);
                setCell(row, 4, format(score.getExamScore()), bodyStyle);
                setCell(row, 5, format(score.getTotalScore()), bodyStyle);
                setCell(row, 6, format(score.getGradePoint()), bodyStyle);
                setCell(row, 7, statusText(score.getStatus()), bodyStyle);
                setCell(row, 8, score.getRemark() == null ? "" : score.getRemark(), bodyStyle);
            }

            int[] widths = {6, 16, 10, 10, 10, 10, 8, 10, 24};
            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, widths[i] * 256);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    /**
     * 导出学生个人成绩单
     */
    public byte[] exportTranscript(Long studentId) throws IOException {
        Student student = studentMapper.findById(studentId);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        List<Score> scores = scoreMapper.selectByStudent(studentId, null);
        Map<String, Object> summary = statMapper.studentSummary(studentId);

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("成绩单");
            CellStyle titleStyle = titleStyle(workbook);
            CellStyle headerStyle = headerStyle(workbook);
            CellStyle bodyStyle = bodyStyle(workbook);

            Row title = sheet.createRow(0);
            Cell titleCell = title.createCell(0);
            titleCell.setCellValue("江西理工大学学生成绩单");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 7));
            title.setHeightInPoints(30);

            Row info1 = sheet.createRow(1);
            info1.createCell(0).setCellValue("学号：" + student.getStudentNo());
            info1.createCell(2).setCellValue("姓名：" + student.getName());
            info1.createCell(4).setCellValue("班级：" + student.getClassName());
            Row info2 = sheet.createRow(2);
            info2.createCell(0).setCellValue("专业：" + student.getMajorName());
            info2.createCell(2).setCellValue("学院：" + student.getCollegeName());

            String[] headers = {"课程编号", "课程名称", "课程性质", "学分", "平时", "期末", "总评", "绩点"};
            Row header = sheet.createRow(3);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 4;
            for (Score score : scores) {
                Row row = sheet.createRow(rowIndex++);
                setCell(row, 0, score.getCourseNo(), bodyStyle);
                setCell(row, 1, score.getCourseName(), bodyStyle);
                setCell(row, 2, score.getCourseType(), bodyStyle);
                setCell(row, 3, format(score.getCredit()), bodyStyle);
                setCell(row, 4, format(score.getUsualScore()), bodyStyle);
                setCell(row, 5, format(score.getExamScore()), bodyStyle);
                setCell(row, 6, format(score.getTotalScore()), bodyStyle);
                setCell(row, 7, format(score.getGradePoint()), bodyStyle);
            }

            Row summaryRow = sheet.createRow(rowIndex + 1);
            summaryRow.createCell(0).setCellValue("平均分：" + value(summary, "avgScore"));
            summaryRow.createCell(2).setCellValue("平均绩点：" + value(summary, "gpa"));
            summaryRow.createCell(4).setCellValue("已修学分：" + value(summary, "earnedCredit"));
            summaryRow.createCell(6).setCellValue("不及格门数：" + value(summary, "failCount"));

            int[] widths = {12, 24, 10, 8, 8, 8, 8, 8};
            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, widths[i] * 256);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private String value(Map<String, Object> map, String key) {
        Object value = map == null ? null : map.get(key);
        return value == null ? "-" : String.valueOf(value);
    }

    private String format(Double value) {
        if (value == null) {
            return "";
        }
        if (value == Math.floor(value)) {
            return String.valueOf(value.intValue());
        }
        return String.format("%.1f", value);
    }

    private String statusText(Integer status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case 0 -> "待录入";
            case 1 -> "已提交";
            case 2 -> "已发布";
            case 3 -> "已退回";
            default -> "";
        };
    }

    private void setCell(Row row, int index, String value, CellStyle style) {
        Cell cell = row.createCell(index);
        cell.setCellValue(value == null ? "" : value);
        cell.setCellStyle(style);
    }

    private CellStyle titleStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontName("微软雅黑");
        font.setFontHeightInPoints((short) 15);
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle headerStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontName("微软雅黑");
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle bodyStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontName("微软雅黑");
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }
}
