package com.jxust.grade.controller;

import com.jxust.grade.annotation.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.College;
import com.jxust.grade.service.CollegeService;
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
 * 学院管理接口
 */
@RestController
@RequestMapping("/api/colleges")
public class CollegeController {

    private final CollegeService collegeService;

    public CollegeController(CollegeService collegeService) {
        this.collegeService = collegeService;
    }

    @GetMapping
    public Result<List<College>> list(@RequestParam(required = false) String keyword) {
        return Result.ok(collegeService.list(keyword));
    }

    @GetMapping("/{id}")
    public Result<College> detail(@PathVariable Long id) {
        return Result.ok(collegeService.get(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> create(@Valid @RequestBody College college) {
        collegeService.create(college);
        return Result.ok("新增成功", null);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody College college) {
        college.setId(id);
        collegeService.update(college);
        return Result.ok("修改成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        collegeService.delete(id);
        return Result.ok("删除成功", null);
    }
}
