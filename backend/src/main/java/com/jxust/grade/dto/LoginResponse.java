package com.jxust.grade.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录响应
 */
@Data
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String role;
    /** 学生ID 或 教师ID */
    private Long refId;
    /** 学生/教师所属班级、学院等展示信息 */
    private String extraInfo;
}
