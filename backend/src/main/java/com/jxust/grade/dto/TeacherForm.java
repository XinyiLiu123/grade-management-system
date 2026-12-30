package com.jxust.grade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 教师信息表单（新增/修改共用）
 */
@Data
public class TeacherForm {

    private Long id;

    @NotBlank(message = "工号不能为空")
    private String teacherNo;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String gender = "男";

    @NotNull(message = "请选择所属学院")
    private Long collegeId;

    private String title = "讲师";

    private String phone;

    /** 登录账号，默认与工号一致 */
    private String username;

    private String password;
}
