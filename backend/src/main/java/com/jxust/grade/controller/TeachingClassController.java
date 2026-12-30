package com.jxust.grade.controller;

import com.jxust.grade.annotation.RequireRole;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.security.UserContext;
import com.jxust.grade.service.TeachingClassService;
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
 * 教学班（开课）管理接口
 */
@RestController
@RequestMapping("/api/teaching-classes")
public class TeachingClassController {

    private final TeachingClassService teachingClassService;

    public TeachingClassController(TeachingClassService teachingClassService) {
        this.teachingClassService = teachingClassService;
    }

    @GetMapping
    public Result<PageResult<TeachingClass>> page(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) Long semesterId,
                                                  @RequestParam(required = false) Long teacherId,
                                                  @RequestParam(required = false) Long classId,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(required = false) Integer scoreStatus,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return Result.ok(teachingClassService.page(keyword, semesterId, teacherId, classId, status, scoreStatus, page, size));
    }

    /** 教师本人的教学班 */
    @GetMapping("/mine")
    @RequireRole("TEACHER")
    public Result<List<TeachingClass>> mine(@RequestParam(required = false) Long semesterId) {
        return Result.ok(teachingClassService.listByTeacher(UserContext.teacherId(), semesterId));
    }

    @GetMapping("/{id}")
    public Result<TeachingClass> detail(@PathVariable Long id) {
        return Result.ok(teachingClassService.get(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> create(@Valid @RequestBody TeachingClass teachingClass) {
        teachingClassService.create(teachingClass);
        return Result.ok("开课成功，已按班级名单生成成绩记录", null);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody TeachingClass teachingClass) {
        teachingClass.setId(id);
        teachingClassService.update(teachingClass);
        return Result.ok("修改成功", null);
    }

    @PutMapping("/{id}/status")
    @RequireRole("ADMIN")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        teachingClassService.changeStatus(id, status);
        return Result.ok("状态更新成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        teachingClassService.delete(id);
        return Result.ok("删除成功", null);
    }
}
