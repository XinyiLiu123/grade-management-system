package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.mapper.SemesterMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 学期管理
 */
@Service
public class SemesterService {

    private final SemesterMapper semesterMapper;
    private final TeachingClassMapper teachingClassMapper;

    public SemesterService(SemesterMapper semesterMapper, TeachingClassMapper teachingClassMapper) {
        this.semesterMapper = semesterMapper;
        this.teachingClassMapper = teachingClassMapper;
    }

    public List<Semester> list() {
        return semesterMapper.selectAll();
    }

    public Semester current() {
        return semesterMapper.findCurrent();
    }

    public Semester get(Long id) {
        Semester semester = semesterMapper.findById(id);
        if (semester == null) {
            throw new BusinessException("学期不存在");
        }
        return semester;
    }

    @Transactional
    public void create(Semester semester) {
        validate(semester, null);
        if (semester.getIsCurrent() != null && semester.getIsCurrent() == 1) {
            semesterMapper.clearCurrent(null);
        }
        semesterMapper.insert(semester);
    }

    @Transactional
    public void update(Semester semester) {
        if (semester.getId() == null) {
            throw new BusinessException("学期ID不能为空");
        }
        get(semester.getId());
        validate(semester, semester.getId());
        if (semester.getIsCurrent() != null && semester.getIsCurrent() == 1) {
            semesterMapper.clearCurrent(semester.getId());
        }
        semesterMapper.update(semester);
    }

    @Transactional
    public void setCurrent(Long id) {
        get(id);
        semesterMapper.clearCurrent(id);
        Semester semester = semesterMapper.findById(id);
        semester.setIsCurrent(1);
        semesterMapper.update(semester);
    }

    public void delete(Long id) {
        get(id);
        if (teachingClassMapper.countBySemester(id) > 0) {
            throw new BusinessException("该学期已有开课记录，无法删除");
        }
        semesterMapper.deleteById(id);
    }

    private void validate(Semester semester, Long excludeId) {
        if (!StringUtils.hasText(semester.getName())) {
            throw new BusinessException("学期名称不能为空");
        }
        if (semester.getStartDate() == null || semester.getEndDate() == null) {
            throw new BusinessException("请填写学期起止日期");
        }
        if (!semester.getStartDate().isBefore(semester.getEndDate())) {
            throw new BusinessException("开始日期必须早于结束日期");
        }
        if (semesterMapper.countByName(semester.getName().trim(), excludeId) > 0) {
            throw new BusinessException("学期名称已存在");
        }
        if (semester.getIsCurrent() == null) {
            semester.setIsCurrent(0);
        }
    }
}
