package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.dto.ScoreItem;
import com.jxust.grade.dto.ScoreSaveRequest;
import com.jxust.grade.entity.Score;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.mapper.ScoreMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import com.jxust.grade.security.LoginUser;
import com.jxust.grade.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 成绩业务：录入、提交、审核发布、退回、查询
 */
@Service
public class ScoreService {

    /** 平时成绩权重 */
    private static final double USUAL_WEIGHT = 0.3;
    /** 期末成绩权重 */
    private static final double EXAM_WEIGHT = 0.7;

    private final ScoreMapper scoreMapper;
    private final TeachingClassMapper teachingClassMapper;

    public ScoreService(ScoreMapper scoreMapper, TeachingClassMapper teachingClassMapper) {
        this.scoreMapper = scoreMapper;
        this.teachingClassMapper = teachingClassMapper;
    }

    public List<Score> listByTeachingClass(Long teachingClassId) {
        requireAccess(teachingClassId);
        return scoreMapper.selectByTeachingClass(teachingClassId);
    }

    /**
     * 批量保存成绩（教师本人、且教学班处于“待录入/已退回”状态）
     */
    @Transactional
    public void saveBatch(ScoreSaveRequest request) {
        TeachingClass tc = requireTeacherAccess(request.getTeachingClassId());
        if (tc.getStatus() != null && tc.getStatus() == 2) {
            throw new BusinessException("该教学班已结课，不能修改成绩");
        }
        List<Score> roster = scoreMapper.selectByTeachingClass(request.getTeachingClassId());
        if (roster.isEmpty()) {
            throw new BusinessException("该教学班暂无学生名单");
        }
        if (!roster.isEmpty() && roster.get(0).getStatus() != null && roster.get(0).getStatus() == 2) {
            throw new BusinessException("成绩已发布，如需修改请联系教务退回");
        }
        if (roster.get(0).getStatus() != null && roster.get(0).getStatus() == 1) {
            throw new BusinessException("成绩已提交待审核，如需修改请联系教务退回");
        }

        for (ScoreItem item : request.getItems()) {
            Score score = scoreMapper.findById(item.getId());
            if (score == null || !score.getTeachingClassId().equals(request.getTeachingClassId())) {
                throw new BusinessException("成绩记录不属于当前教学班");
            }
            if (item.getUsualScore() != null && (item.getUsualScore() < 0 || item.getUsualScore() > 100)) {
                throw new BusinessException("平时成绩必须在 0-100 之间");
            }
            if (item.getExamScore() != null && (item.getExamScore() < 0 || item.getExamScore() > 100)) {
                throw new BusinessException("期末成绩必须在 0-100 之间");
            }
            score.setUsualScore(item.getUsualScore());
            score.setExamScore(item.getExamScore());
            score.setRemark(item.getRemark());
            if (item.getUsualScore() != null && item.getExamScore() != null) {
                double total = round1(item.getUsualScore() * USUAL_WEIGHT + item.getExamScore() * EXAM_WEIGHT);
                score.setTotalScore(total);
                score.setGradePoint(calcGradePoint(total));
            } else {
                score.setTotalScore(null);
                score.setGradePoint(null);
            }
            scoreMapper.update(score);
        }
    }

    /**
     * 提交成绩：必须全部录入
     */
    @Transactional
    public void submit(Long teachingClassId) {
        TeachingClass tc = requireTeacherAccess(teachingClassId);
        int all = scoreMapper.countAll(teachingClassId);
        if (all == 0) {
            throw new BusinessException("该教学班暂无学生名单");
        }
        int entered = scoreMapper.countEntered(teachingClassId);
        if (entered < all) {
            throw new BusinessException("还有 " + (all - entered) + " 名学生未录入完整成绩，无法提交");
        }
        Score probe = scoreMapper.selectByTeachingClass(teachingClassId).get(0);
        if (probe.getStatus() != null && probe.getStatus() == 2) {
            throw new BusinessException("成绩已发布，不能重复提交");
        }
        scoreMapper.updateStatusByTeachingClass(teachingClassId, 1, LocalDateTime.now(), null, null);
    }

    /**
     * 教务审核发布：已提交 -> 已发布
     */
    @Transactional
    public void publish(Long teachingClassId) {
        requireAdmin();
        TeachingClass tc = getTeachingClass(teachingClassId);
        int all = scoreMapper.countAll(teachingClassId);
        if (all == 0) {
            throw new BusinessException("该教学班暂无学生名单");
        }
        if (scoreMapper.countEntered(teachingClassId) < all) {
            throw new BusinessException("仍有学生成绩未录入，不能发布");
        }
        scoreMapper.updateStatusByTeachingClass(teachingClassId, 2, null, LocalDateTime.now(), null);
        tc.setStatus(2);
        teachingClassMapper.update(tc);
    }

    /**
     * 撤回发布：已发布 -> 已提交
     */
    @Transactional
    public void revoke(Long teachingClassId) {
        requireAdmin();
        getTeachingClass(teachingClassId);
        scoreMapper.updateStatusByTeachingClass(teachingClassId, 1, null, null, null);
    }

    /**
     * 退回修改：已提交/已发布 -> 已退回
     */
    @Transactional
    public void returnBack(Long teachingClassId, String remark) {
        requireAdmin();
        getTeachingClass(teachingClassId);
        scoreMapper.updateStatusByTeachingClass(teachingClassId, 3, null, null,
                remark == null || remark.isBlank() ? "教务退回，请核对后重新提交" : remark);
    }

    /**
     * 学生查询本人已发布成绩
     */
    public List<Score> myScores(Long semesterId) {
        Long studentId = UserContext.studentId();
        return scoreMapper.selectByStudent(studentId, semesterId);
    }

    /**
     * 计算绩点：总评<60 记 0，否则 (总评-50)/10，最高 5.0
     */
    public static double calcGradePoint(double total) {
        if (total < 60) {
            return 0;
        }
        double gp = (total - 50) / 10.0;
        return Math.min(5.0, Math.round(gp * 100) / 100.0);
    }

    private static double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }

    private TeachingClass getTeachingClass(Long id) {
        TeachingClass tc = teachingClassMapper.findById(id);
        if (tc == null) {
            throw new BusinessException("教学班不存在");
        }
        return tc;
    }

    /** 校验当前用户可查看该教学班（管理员或任课教师） */
    private void requireAccess(Long teachingClassId) {
        LoginUser user = UserContext.require();
        TeachingClass tc = getTeachingClass(teachingClassId);
        if ("TEACHER".equals(user.getRole()) && !tc.getTeacherId().equals(user.getRefId())) {
            throw new BusinessException(403, "只能查看本人任教的教学班");
        }
        if ("STUDENT".equals(user.getRole())) {
            throw new BusinessException(403, "学生无权查看教学班名单");
        }
    }

    /** 校验当前用户是该教学班任课教师 */
    private TeachingClass requireTeacherAccess(Long teachingClassId) {
        LoginUser user = UserContext.require();
        if (!"TEACHER".equals(user.getRole())) {
            throw new BusinessException(403, "仅任课教师可录入成绩");
        }
        TeachingClass tc = getTeachingClass(teachingClassId);
        if (!tc.getTeacherId().equals(user.getRefId())) {
            throw new BusinessException(403, "只能录入本人任教的教学班成绩");
        }
        return tc;
    }

    private void requireAdmin() {
        LoginUser user = UserContext.require();
        if (!"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "仅教务管理员可执行该操作");
        }
    }
}
