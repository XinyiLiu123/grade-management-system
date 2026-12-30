package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教师
 */
@Data
public class Teacher {

    private Long id;
    private Long userId;
    private String teacherNo;
    private String name;
    private String gender;
    private Long collegeId;
    private String title;
    private String phone;
    private LocalDateTime createTime;

    /** 非表字段 */
    private String collegeName;
    private String username;
}
