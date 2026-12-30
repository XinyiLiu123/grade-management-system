package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学院
 */
@Data
public class College {

    private Long id;
    private String collegeNo;
    private String name;
    private String dean;
    private String phone;
    private LocalDateTime createTime;

    /** 非表字段：学院下属专业数 */
    private Integer majorCount;
}
