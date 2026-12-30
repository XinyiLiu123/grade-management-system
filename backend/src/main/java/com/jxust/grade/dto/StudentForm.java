package com.jxust.grade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学生信息表单（新增/修改共用）
 */
@Data
public class StudentForm {

    private Long id;

    @NotBlank(message = "学号不能为空")
    private String studentNo;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String gender = "男";

    @NotNull(message = "请选择所属班级")
    private Long classId;

    private Integer enrollYear;

    private String phone;

    private String email;

    private String status = "在读";

    /** 登录账号，默认与学号一致 */
    private String username;

    /** 新增时若不填写，默认 123456 */
    private String password;
}
