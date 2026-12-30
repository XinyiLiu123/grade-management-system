package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学期
 */
@Data
public class Semester {

    private Long id;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    /** 1-当前学期 0-非当前学期 */
    private Integer isCurrent;
    private LocalDateTime createTime;
}
