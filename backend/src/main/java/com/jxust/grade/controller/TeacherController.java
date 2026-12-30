package com.jxust.grade.controller;

import com.jxust.grade.annotation.RequireRole;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.TeacherForm;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.service.TeacherService;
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
 * 教师管理接口
 */
@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public Result<PageResult<Teacher>> page(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Long collegeId,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(teacherService.page(keyword, collegeId, page, size));
    }

    @GetMapping("/all")
    public Result<List<Teacher>> all() {
        return Result.ok(teacherService.listAll());
    }

    @GetMapping("/{id}")
    public Result<Teacher> detail(@PathVariable Long id) {
        return Result.ok(teacherService.get(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> create(@Valid @RequestBody TeacherForm form) {
        teacherService.create(form);
        return Result.ok("新增成功，初始密码为 123456", null);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody TeacherForm form) {
        form.setId(id);
        teacherService.update(form);
        return Result.ok("修改成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        teacherService.delete(id);
        return Result.ok("删除成功", null);
    }

    @PutMapping("/{id}/reset-password")
    @RequireRole("ADMIN")
    public Result<Void> resetPassword(@PathVariable Long id) {
        teacherService.resetPassword(id);
        return Result.ok("密码已重置为 123456", null);
    }
}
