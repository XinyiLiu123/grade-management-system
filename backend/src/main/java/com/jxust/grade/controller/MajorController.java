package com.jxust.grade.controller;

import com.jxust.grade.annotation.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Major;
import com.jxust.grade.service.MajorService;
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
 * 专业管理接口
 */
@RestController
@RequestMapping("/api/majors")
public class MajorController {

    private final MajorService majorService;

    public MajorController(MajorService majorService) {
        this.majorService = majorService;
    }

    @GetMapping
    public Result<List<Major>> list(@RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Long collegeId) {
        return Result.ok(majorService.list(keyword, collegeId));
    }

    @GetMapping("/{id}")
    public Result<Major> detail(@PathVariable Long id) {
        return Result.ok(majorService.get(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> create(@Valid @RequestBody Major major) {
        majorService.create(major);
        return Result.ok("新增成功", null);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody Major major) {
        major.setId(id);
        majorService.update(major);
        return Result.ok("修改成功", null);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        majorService.delete(id);
        return Result.ok("删除成功", null);
    }
}
