package com.jxust.grade.controller;

import com.jxust.grade.annotation.RequireRole;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.StudentForm;
import com.jxust.grade.entity.Student;
import com.jxust.grade.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 学生管理接口
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public Result<PageResult<Student>> page(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Long classId,
                                            @RequestParam(required = false) Long majorId,
                                            @RequestParam(required = false) Long collegeId,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(studentService.page(keyword, classId, majorId, collegeId, status, page, size));
    }

    @GetMapping("/by-class/{classId}")
    @RequireRole({"ADMIN", "TEACHER"})
    public Result<List<Student>> byClass(@PathVariable Long classId) {
        return Result.ok(studentService.listByClass(classId));
    }

    @GetMapping("/{id}")
    public Result<Student> detail(@PathVariable Long id) {
        return Result.ok(studentService.get(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> create(@Valid @RequestBody StudentForm form) {
        studentService.create(form);
        return Result.ok("新增成功，初始密码为 123456", null);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody StudentForm form) {
        form.setId(id);
        studentService.update(form);
        return Result.ok("修改成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return Result.ok("删除成功", null);
    }

    @PutMapping("/{id}/reset-password")
    @RequireRole("ADMIN")
    public Result<Void> resetPassword(@PathVariable Long id) {
        studentService.resetPassword(id);
        return Result.ok("密码已重置为 123456", null);
    }
}
