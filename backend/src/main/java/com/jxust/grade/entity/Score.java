package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学生成绩
 */
@Data
public class Score {

    private Long id;
    private Long studentId;
    private Long teachingClassId;
    private Double usualScore;
    private Double examScore;
    private Double totalScore;
    private Double gradePoint;
    /** 0-待录入 1-已提交 2-已发布 3-已退回 */
    private Integer status;
    private LocalDateTime submitTime;
    private LocalDateTime publishTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 非表字段 */
    private String studentNo;
    private String studentName;
    private String className;
    private String courseNo;
    private String courseName;
    private Double credit;
    private String courseType;
    private String semesterName;
    private Long semesterId;
    private String teacherName;
    private String classCode;
    private Integer classRank;
}
