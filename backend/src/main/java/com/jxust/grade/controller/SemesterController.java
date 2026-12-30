package com.jxust.grade.controller;

import com.jxust.grade.annotation.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.service.SemesterService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 学期管理接口
 */
@RestController
@RequestMapping("/api/semesters")
public class SemesterController {

    private final SemesterService semesterService;

    public SemesterController(SemesterService semesterService) {
        this.semesterService = semesterService;
    }

    @GetMapping
    public Result<List<Semester>> list() {
        return Result.ok(semesterService.list());
    }

    @GetMapping("/current")
    public Result<Semester> current() {
        return Result.ok(semesterService.current());
    }

    @GetMapping("/{id}")
    public Result<Semester> detail(@PathVariable Long id) {
        return Result.ok(semesterService.get(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> create(@Valid @RequestBody Semester semester) {
        semesterService.create(semester);
        return Result.ok("新增成功", null);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody Semester semester) {
        semester.setId(id);
        semesterService.update(semester);
        return Result.ok("修改成功", null);
    }

    @PutMapping("/{id}/current")
    @RequireRole("ADMIN")
    public Result<Void> setCurrent(@PathVariable Long id) {
        semesterService.setCurrent(id);
        return Result.ok("已设为当前学期", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        semesterService.delete(id);
        return Result.ok("删除成功", null);
    }
}
