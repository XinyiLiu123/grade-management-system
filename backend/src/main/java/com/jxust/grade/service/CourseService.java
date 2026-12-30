package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.Course;
import com.jxust.grade.mapper.CollegeMapper;
import com.jxust.grade.mapper.CourseMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 课程管理
 */
@Service
public class CourseService {

    private final CourseMapper courseMapper;
    private final CollegeMapper collegeMapper;
    private final TeachingClassMapper teachingClassMapper;

    public CourseService(CourseMapper courseMapper, CollegeMapper collegeMapper,
                         TeachingClassMapper teachingClassMapper) {
        this.courseMapper = courseMapper;
        this.collegeMapper = collegeMapper;
        this.teachingClassMapper = teachingClassMapper;
    }

    public List<Course> list(String keyword, Long collegeId, String courseType, int page, int size) {
        return courseMapper.selectPage(keyword, collegeId, courseType, (page - 1) * size, size);
    }

    public long count(String keyword, Long collegeId, String courseType) {
        return courseMapper.countPage(keyword, collegeId, courseType);
    }

    public Course get(Long id) {
        Course course = courseMapper.findById(id);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        return course;
    }

    public void create(Course course) {
        validate(course, null);
        courseMapper.insert(course);
    }

    public void update(Course course) {
        if (course.getId() == null) {
            throw new BusinessException("课程ID不能为空");
        }
        get(course.getId());
        validate(course, course.getId());
        courseMapper.update(course);
    }

    public void delete(Long id) {
        get(id);
        if (teachingClassMapper.countByCourse(id) > 0) {
            throw new BusinessException("该课程已有开课记录，无法删除");
        }
        courseMapper.deleteById(id);
    }

    private void validate(Course course, Long excludeId) {
        if (!StringUtils.hasText(course.getCourseNo())) {
            throw new BusinessException("课程编号不能为空");
        }
        if (!StringUtils.hasText(course.getName())) {
            throw new BusinessException("课程名称不能为空");
        }
        if (course.getCredit() == null || course.getCredit().doubleValue() <= 0) {
            throw new BusinessException("学分必须大于0");
        }
        if (course.getHours() == null || course.getHours() <= 0) {
            throw new BusinessException("学时必须大于0");
        }
        if (course.getCollegeId() == null || collegeMapper.findById(course.getCollegeId()) == null) {
            throw new BusinessException("请选择有效的开课学院");
        }
        if (courseMapper.countByNo(course.getCourseNo().trim(), excludeId) > 0) {
            throw new BusinessException("课程编号已存在");
        }
        if (!StringUtils.hasText(course.getCourseType())) {
            course.setCourseType("必修");
        }
    }
}
