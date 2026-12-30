package com.jxust.grade.mapper;

import com.jxust.grade.entity.Course;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程 Mapper
 */
public interface CourseMapper {

    List<Course> selectPage(@Param("keyword") String keyword,
                            @Param("collegeId") Long collegeId,
                            @Param("courseType") String courseType,
                            @Param("offset") int offset,
                            @Param("size") int size);

    long countPage(@Param("keyword") String keyword,
                   @Param("collegeId") Long collegeId,
                   @Param("courseType") String courseType);

    List<Course> selectAll();

    Course findById(@Param("id") Long id);

    int insert(Course course);

    int update(Course course);

    int deleteById(@Param("id") Long id);

    int countByNo(@Param("courseNo") String courseNo, @Param("excludeId") Long excludeId);
}
