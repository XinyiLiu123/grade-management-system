package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.College;
import com.jxust.grade.mapper.CollegeMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 学院管理
 */
@Service
public class CollegeService {

    private final CollegeMapper collegeMapper;

    public CollegeService(CollegeMapper collegeMapper) {
        this.collegeMapper = collegeMapper;
    }

    public List<College> list(String keyword) {
        return collegeMapper.selectList(keyword);
    }

    public College get(Long id) {
        College college = collegeMapper.findById(id);
        if (college == null) {
            throw new BusinessException("学院不存在");
        }
        return college;
    }

    public void create(College college) {
        validate(college, null);
        collegeMapper.insert(college);
    }

    public void update(College college) {
        if (college.getId() == null) {
            throw new BusinessException("学院ID不能为空");
        }
        get(college.getId());
        validate(college, college.getId());
        collegeMapper.update(college);
    }

    public void delete(Long id) {
        get(id);
        if (collegeMapper.countMajors(id) > 0) {
            throw new BusinessException("该学院下仍有专业，无法删除");
        }
        collegeMapper.deleteById(id);
    }

    private void validate(College college, Long excludeId) {
        if (!StringUtils.hasText(college.getCollegeNo())) {
            throw new BusinessException("学院编号不能为空");
        }
        if (!StringUtils.hasText(college.getName())) {
            throw new BusinessException("学院名称不能为空");
        }
        if (collegeMapper.countByNo(college.getCollegeNo().trim(), excludeId) > 0) {
            throw new BusinessException("学院编号已存在");
        }
    }
}
