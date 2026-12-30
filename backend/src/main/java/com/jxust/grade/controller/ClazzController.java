package com.jxust.grade.controller;

import com.jxust.grade.annotation.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Clazz;
import com.jxust.grade.service.ClazzService;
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
 * 班级管理接口
 */
@RestController
@RequestMapping("/api/classes")
public class ClazzController {

    private final ClazzService clazzService;

    public ClazzController(ClazzService clazzService) {
        this.clazzService = clazzService;
    }

    @GetMapping
    public Result<List<Clazz>> list(@RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Long majorId,
                                    @RequestParam(required = false) Long collegeId) {
        return Result.ok(clazzService.list(keyword, majorId, collegeId));
    }

    @GetMapping("/by-major/{majorId}")
    public Result<List<Clazz>> byMajor(@PathVariable Long majorId) {
        return Result.ok(clazzService.listByMajor(majorId));
    }

    @GetMapping("/{id}")
    public Result<Clazz> detail(@PathVariable Long id) {
        return Result.ok(clazzService.get(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> create(@Valid @RequestBody Clazz clazz) {
        clazzService.create(clazz);
        return Result.ok("新增成功", null);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody Clazz clazz) {
        clazz.setId(id);
        clazzService.update(clazz);
        return Result.ok("修改成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        clazzService.delete(id);
        return Result.ok("删除成功", null);
    }
}
