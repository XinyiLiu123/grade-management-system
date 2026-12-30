package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户
 */
@Data
public class User {

    private Long id;
    private String username;
    private String password;
    /** ADMIN / TEACHER / STUDENT */
    private String role;
    private String realName;
    /** 1-正常 0-禁用 */
    private Integer status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
