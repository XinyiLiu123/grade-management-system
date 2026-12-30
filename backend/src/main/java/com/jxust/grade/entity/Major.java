package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专业
 */
@Data
public class Major {

    private Long id;
    private Long collegeId;
    private String majorNo;
    private String name;
    private String degree;
    private Integer duration;
    private LocalDateTime createTime;

    /** 非表字段 */
    private String collegeName;
    private Integer classCount;
}
