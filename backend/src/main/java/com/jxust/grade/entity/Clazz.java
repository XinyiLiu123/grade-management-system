package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 行政班级
 */
@Data
public class Clazz {

    private Long id;
    private Long majorId;
    private String classNo;
    private String name;
    private Integer grade;
    private String counselor;
    private LocalDateTime createTime;

    /** 非表字段 */
    private String majorName;
    private String collegeName;
    private Integer studentCount;
}
