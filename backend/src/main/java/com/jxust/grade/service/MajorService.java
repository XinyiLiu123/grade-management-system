package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.Major;
import com.jxust.grade.mapper.CollegeMapper;
import com.jxust.grade.mapper.MajorMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 专业管理
 */
@Service
public class MajorService {

    private final MajorMapper majorMapper;
    private final CollegeMapper collegeMapper;

    public MajorService(MajorMapper majorMapper, CollegeMapper collegeMapper) {
        this.majorMapper = majorMapper;
        this.collegeMapper = collegeMapper;
    }

    public List<Major> list(String keyword, Long collegeId) {
        return majorMapper.selectList(keyword, collegeId);
    }

    public Major get(Long id) {
        Major major = majorMapper.findById(id);
        if (major == null) {
            throw new BusinessException("专业不存在");
        }
        return major;
    }

    public void create(Major major) {
        validate(major, null);
        majorMapper.insert(major);
    }

    public void update(Major major) {
        if (major.getId() == null) {
            throw new BusinessException("专业ID不能为空");
        }
        get(major.getId());
        validate(major, major.getId());
        majorMapper.update(major);
    }

    public void delete(Long id) {
        get(id);
        if (majorMapper.countClasses(id) > 0) {
            throw new BusinessException("该专业下仍有班级，无法删除");
        }
        majorMapper.deleteById(id);
    }

    private void validate(Major major, Long excludeId) {
        if (!StringUtils.hasText(major.getMajorNo())) {
            throw new BusinessException("专业编号不能为空");
        }
        if (!StringUtils.hasText(major.getName())) {
            throw new BusinessException("专业名称不能为空");
        }
        if (major.getCollegeId() == null || collegeMapper.findById(major.getCollegeId()) == null) {
            throw new BusinessException("请选择有效的所属学院");
        }
        if (majorMapper.countByNo(major.getMajorNo().trim(), excludeId) > 0) {
            throw new BusinessException("专业编号已存在");
        }
        if (major.getDuration() == null) {
            major.setDuration(4);
        }
    }
}
