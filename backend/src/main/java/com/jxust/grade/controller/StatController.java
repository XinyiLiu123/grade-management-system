package com.jxust.grade.controller;

import com.jxust.grade.annotation.RequireRole;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.Result;
import com.jxust.grade.security.LoginUser;
import com.jxust.grade.security.UserContext;
import com.jxust.grade.service.StatService;
import com.jxust.grade.service.TeachingClassService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 统计分析接口
 */
@RestController
@RequestMapping("/api/stats")
public class StatController {

    private final StatService statService;
    private final TeachingClassService teachingClassService;

    public StatController(StatService statService, TeachingClassService teachingClassService) {
        this.statService = statService;
        this.teachingClassService = teachingClassService;
    }

    /** 管理员首页 */
    @GetMapping("/dashboard")
    @RequireRole("ADMIN")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(statService.dashboard());
    }

    /** 教学班统计（管理员 / 任课教师） */
    @GetMapping("/teaching-class/{id}")
    @RequireRole({"ADMIN", "TEACHER"})
    public Result<Map<String, Object>> teachingClassStat(@PathVariable Long id) {
        LoginUser user = UserContext.require();
        if ("TEACHER".equals(user.getRole())
                && !teachingClassService.get(id).getTeacherId().equals(user.getRefId())) {
            throw new BusinessException(403, "只能查看本人任教教学班的统计");
        }
        return Result.ok(statService.teachingClassStat(id));
    }

    /** 学生学业统计（学生本人 / 管理员 / 教师） */
    @GetMapping("/student/{id}")
    public Result<Map<String, Object>> studentStat(@PathVariable Long id) {
        LoginUser user = UserContext.require();
        if ("STUDENT".equals(user.getRole())) {
            if (!id.equals(user.getRefId())) {
                throw new BusinessException(403, "只能查看本人成绩统计");
            }
        }
        return Result.ok(statService.studentStat(id));
    }

    /** 我的学业统计（学生） */
    @GetMapping("/my")
    @RequireRole("STUDENT")
    public Result<Map<String, Object>> myStat() {
        return Result.ok(statService.studentStat(UserContext.studentId()));
    }

    /** 教师首页 */
    @GetMapping("/teacher")
    @RequireRole("TEACHER")
    public Result<Map<String, Object>> teacherOverview() {
        return Result.ok(statService.teacherOverview(UserContext.teacherId()));
    }

    /** 班级排名 */
    @GetMapping("/class-ranking")
    @RequireRole({"ADMIN", "TEACHER"})
    public Result<List<Map<String, Object>>> classRanking(@RequestParam(required = false) Long semesterId,
                                                          @RequestParam(required = false) Long classId) {
        return Result.ok(statService.classRanking(semesterId, classId));
    }
}
