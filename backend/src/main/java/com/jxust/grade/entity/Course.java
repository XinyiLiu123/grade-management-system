package com.jxust.grade.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程（课程库）
 */
@Data
public class Course {

    private Long id;
    private String courseNo;
    private String name;
    private BigDecimal credit;
    private Integer hours;
    /** 必修 / 选修 / 公选 */
    private String courseType;
    private Long collegeId;
    private String description;
    private LocalDateTime createTime;

    /** 非表字段 */
    private String collegeName;
}
