package com.jxust.grade.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 教学班（某学期、某教师、某行政班的一门开课记录）
 */
@Data
public class TeachingClass {

    private Long id;
    private String classCode;
    private Long courseId;
    private Long teacherId;
    private Long semesterId;
    private Long classId;
    private Integer capacity;
    /** 0-未开课 1-进行中 2-已结课 */
    private Integer status;
    private LocalDateTime createTime;

    /** 非表字段 */
    private String courseNo;
    private String courseName;
    private BigDecimal credit;
    private String courseType;
    private String teacherName;
    private String teacherNo;
    private String semesterName;
    private String className;
    private String classNo;
    private String majorName;
    private String collegeName;
    private Integer studentCount;
    private Integer enteredCount;
    private Integer publishedCount;
    /** 非表字段：该教学班成绩所处状态（0-待录入 1-已提交 2-已发布 3-已退回） */
    private Integer scoreStatus;
}
