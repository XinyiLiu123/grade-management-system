package com.jxust.grade.mapper;

import com.jxust.grade.entity.Teacher;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 教师 Mapper
 */
public interface TeacherMapper {

    List<Teacher> selectPage(@Param("keyword") String keyword,
                             @Param("collegeId") Long collegeId,
                             @Param("offset") int offset,
                             @Param("size") int size);

    long countPage(@Param("keyword") String keyword, @Param("collegeId") Long collegeId);

    List<Teacher> selectAll();

    Teacher findById(@Param("id") Long id);

    Teacher findByUserId(@Param("userId") Long userId);

    int insert(Teacher teacher);

    int update(Teacher teacher);

    int deleteById(@Param("id") Long id);

    int countByTeacherNo(@Param("teacherNo") String teacherNo, @Param("excludeId") Long excludeId);
}
