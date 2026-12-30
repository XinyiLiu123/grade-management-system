package com.jxust.grade.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录用户上下文对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {

    /** 用户ID */
    private Long id;
    /** 登录账号 */
    private String username;
    /** 角色：ADMIN / TEACHER / STUDENT */
    private String role;
    /** 姓名 */
    private String realName;
    /** 业务主键：学生ID 或 教师ID（管理员为 null） */
    private Long refId;
}
