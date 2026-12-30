package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.Clazz;
import com.jxust.grade.entity.Course;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.mapper.ClazzMapper;
import com.jxust.grade.mapper.CourseMapper;
import com.jxust.grade.mapper.ScoreMapper;
import com.jxust.grade.mapper.SemesterMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 教学班（开课）管理
 */
@Service
public class TeachingClassService {

    private final TeachingClassMapper teachingClassMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final SemesterMapper semesterMapper;
    private final ClazzMapper clazzMapper;
    private final ScoreMapper scoreMapper;

    public TeachingClassService(TeachingClassMapper teachingClassMapper, CourseMapper courseMapper,
                                TeacherMapper teacherMapper, SemesterMapper semesterMapper,
                                ClazzMapper clazzMapper, ScoreMapper scoreMapper) {
        this.teachingClassMapper = teachingClassMapper;
        this.courseMapper = courseMapper;
        this.teacherMapper = teacherMapper;
        this.semesterMapper = semesterMapper;
        this.clazzMapper = clazzMapper;
        this.scoreMapper = scoreMapper;
    }

    public PageResult<TeachingClass> page(String keyword, Long semesterId, Long teacherId, Long classId,
                                          Integer status, Integer scoreStatus, int page, int size) {
        long total = teachingClassMapper.countPage(keyword, semesterId, teacherId, classId, status, scoreStatus);
        List<TeachingClass> list = total == 0 ? List.of()
                : teachingClassMapper.selectPage(keyword, semesterId, teacherId, classId, status, scoreStatus,
                (page - 1) * size, size);
        return new PageResult<>(total, list);
    }

    public List<TeachingClass> listByTeacher(Long teacherId, Long semesterId) {
        return teachingClassMapper.selectByTeacher(teacherId, semesterId);
    }

    public TeachingClass get(Long id) {
        TeachingClass tc = teachingClassMapper.findById(id);
        if (tc == null) {
            throw new BusinessException("教学班不存在");
        }
        return tc;
    }

    /**
     * 新建教学班：校验课程/教师/学期/班级，自动生成教学班代码，并按班级名单生成成绩记录
     */
    @Transactional
    public void create(TeachingClass form) {
        validate(form);
        if (!StringUtils.hasText(form.getClassCode())) {
            form.setClassCode(generateClassCode(form.getSemesterId()));
        } else if (teachingClassMapper.countByCode(form.getClassCode().trim(), null) > 0) {
            throw new BusinessException("教学班代码已存在");
        }
        if (form.getCapacity() == null) {
            form.setCapacity(60);
        }
        if (form.getStatus() == null) {
            form.setStatus(1);
        }
        form.setClassCode(form.getClassCode().trim());
        teachingClassMapper.insert(form);
        scoreMapper.insertRosterByClass(form.getId(), form.getClassId());
    }

    @Transactional
    public void update(TeachingClass form) {
        if (form.getId() == null) {
            throw new BusinessException("教学班ID不能为空");
        }
        TeachingClass exists = get(form.getId());
        validate(form);
        if (!exists.getClassCode().equals(form.getClassCode())
                && teachingClassMapper.countByCode(form.getClassCode().trim(), form.getId()) > 0) {
            throw new BusinessException("教学班代码已存在");
        }

        boolean classChanged = !exists.getClassId().equals(form.getClassId());
        if (classChanged) {
            if (scoreMapper.countEntered(form.getId()) > 0) {
                throw new BusinessException("该教学班已有成绩录入，不能更换授课班级");
            }
            scoreMapper.deleteByTeachingClass(form.getId());
        }

        exists.setClassCode(form.getClassCode().trim());
        exists.setCourseId(form.getCourseId());
        exists.setTeacherId(form.getTeacherId());
        exists.setSemesterId(form.getSemesterId());
        exists.setClassId(form.getClassId());
        exists.setCapacity(form.getCapacity() == null ? 60 : form.getCapacity());
        exists.setStatus(form.getStatus() == null ? exists.getStatus() : form.getStatus());
        teachingClassMapper.update(exists);

        if (classChanged) {
            scoreMapper.insertRosterByClass(exists.getId(), exists.getClassId());
        }
    }

    @Transactional
    public void delete(Long id) {
        get(id);
        if (scoreMapper.countEntered(id) > 0) {
            throw new BusinessException("该教学班已有成绩录入，无法删除");
        }
        scoreMapper.deleteByTeachingClass(id);
        teachingClassMapper.deleteById(id);
    }

    /** 结课/开课状态切换 */
    public void changeStatus(Long id, Integer status) {
        TeachingClass tc = get(id);
        if (status == null || status < 0 || status > 2) {
            throw new BusinessException("状态值不合法");
        }
        tc.setStatus(status);
        teachingClassMapper.update(tc);
    }

    private void validate(TeachingClass form) {
        if (form.getCourseId() == null || courseMapper.findById(form.getCourseId()) == null) {
            throw new BusinessException("请选择有效的课程");
        }
        if (form.getTeacherId() == null || teacherMapper.findById(form.getTeacherId()) == null) {
            throw new BusinessException("请选择有效的任课教师");
        }
        if (form.getSemesterId() == null || semesterMapper.findById(form.getSemesterId()) == null) {
            throw new BusinessException("请选择有效的学期");
        }
        if (form.getClassId() == null || clazzMapper.findById(form.getClassId()) == null) {
            throw new BusinessException("请选择有效的授课班级");
        }
    }

    private String generateClassCode(Long semesterId) {
        String prefix = "TC" + semesterId + "-";
        for (int i = 0; i < 20; i++) {
            String code = prefix + String.format("%04d", ThreadLocalRandom.current().nextInt(1, 10000));
            if (teachingClassMapper.countByCode(code, null) == 0) {
                return code;
            }
        }
        return prefix + System.currentTimeMillis() % 100000;
    }
}
