package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学生
 */
@Data
public class Student {

    private Long id;
    private Long userId;
    private String studentNo;
    private String name;
    private String gender;
    private Long classId;
    private Integer enrollYear;
    private String phone;
    private String email;
    /** 在读 / 休学 / 毕业 */
    private String status;
    private LocalDateTime createTime;

    /** 非表字段（联表查询结果） */
    private String className;
    private String classNo;
    private Long majorId;
    private String majorName;
    private Long collegeId;
    private String collegeName;
    private Integer grade;
    private String username;
}
