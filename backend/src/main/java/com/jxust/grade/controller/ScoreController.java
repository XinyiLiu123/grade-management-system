package com.jxust.grade.controller;

import com.jxust.grade.annotation.RequireRole;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.ScoreSaveRequest;
import com.jxust.grade.entity.Score;
import com.jxust.grade.service.ScoreService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 成绩管理接口
 */
@RestController
@RequestMapping("/api/scores")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    /** 教学班成绩名单（教师本人 / 管理员） */
    @GetMapping
    @RequireRole({"ADMIN", "TEACHER"})
    public Result<List<Score>> list(@RequestParam Long teachingClassId) {
        return Result.ok(scoreService.listByTeachingClass(teachingClassId));
    }

    /** 学生查询本人已发布成绩 */
    @GetMapping("/my")
    @RequireRole("STUDENT")
    public Result<List<Score>> myScores(@RequestParam(required = false) Long semesterId) {
        return Result.ok(scoreService.myScores(semesterId));
    }

    /** 批量保存成绩（教师） */
    @PostMapping("/batch")
    @RequireRole("TEACHER")
    public Result<Void> saveBatch(@Valid @RequestBody ScoreSaveRequest request) {
        scoreService.saveBatch(request);
        return Result.ok("成绩保存成功", null);
    }

    /** 提交成绩 */
    @PostMapping("/submit/{teachingClassId}")
    @RequireRole("TEACHER")
    public Result<Void> submit(@PathVariable Long teachingClassId) {
        scoreService.submit(teachingClassId);
        return Result.ok("成绩已提交，等待教务审核", null);
    }

    /** 审核发布 */
    @PostMapping("/publish/{teachingClassId}")
    @RequireRole("ADMIN")
    public Result<Void> publish(@PathVariable Long teachingClassId) {
        scoreService.publish(teachingClassId);
        return Result.ok("成绩已发布，学生可查询", null);
    }

    /** 撤回发布 */
    @PostMapping("/revoke/{teachingClassId}")
    @RequireRole("ADMIN")
    public Result<Void> revoke(@PathVariable Long teachingClassId) {
        scoreService.revoke(teachingClassId);
        return Result.ok("已撤回发布", null);
    }

    /** 退回修改 */
    @PostMapping("/return/{teachingClassId}")
    @RequireRole("ADMIN")
    public Result<Void> returnBack(@PathVariable Long teachingClassId,
                                   @RequestParam(required = false) String remark) {
        scoreService.returnBack(teachingClassId, remark);
        return Result.ok("已退回任课教师修改", null);
    }
}
