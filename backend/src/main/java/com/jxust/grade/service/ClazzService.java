package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.Clazz;
import com.jxust.grade.mapper.ClazzMapper;
import com.jxust.grade.mapper.MajorMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 班级管理
 */
@Service
public class ClazzService {

    private final ClazzMapper clazzMapper;
    private final MajorMapper majorMapper;

    public ClazzService(ClazzMapper clazzMapper, MajorMapper majorMapper) {
        this.clazzMapper = clazzMapper;
        this.majorMapper = majorMapper;
    }

    public List<Clazz> list(String keyword, Long majorId, Long collegeId) {
        return clazzMapper.selectList(keyword, majorId, collegeId);
    }

    public List<Clazz> listByMajor(Long majorId) {
        return clazzMapper.selectByMajor(majorId);
    }

    public Clazz get(Long id) {
        Clazz clazz = clazzMapper.findById(id);
        if (clazz == null) {
            throw new BusinessException("班级不存在");
        }
        return clazz;
    }

    public void create(Clazz clazz) {
        validate(clazz, null);
        clazzMapper.insert(clazz);
    }

    public void update(Clazz clazz) {
        if (clazz.getId() == null) {
            throw new BusinessException("班级ID不能为空");
        }
        get(clazz.getId());
        validate(clazz, clazz.getId());
        clazzMapper.update(clazz);
    }

    public void delete(Long id) {
        get(id);
        if (clazzMapper.countStudents(id) > 0) {
            throw new BusinessException("该班级下仍有学生，无法删除");
        }
        clazzMapper.deleteById(id);
    }

    private void validate(Clazz clazz, Long excludeId) {
        if (!StringUtils.hasText(clazz.getClassNo())) {
            throw new BusinessException("班级编号不能为空");
        }
        if (!StringUtils.hasText(clazz.getName())) {
            throw new BusinessException("班级名称不能为空");
        }
        if (clazz.getMajorId() == null || majorMapper.findById(clazz.getMajorId()) == null) {
            throw new BusinessException("请选择有效的所属专业");
        }
        if (clazz.getGrade() == null) {
            throw new BusinessException("请填写年级");
        }
        if (clazzMapper.countByNo(clazz.getClassNo().trim(), excludeId) > 0) {
            throw new BusinessException("班级编号已存在");
        }
    }
}
