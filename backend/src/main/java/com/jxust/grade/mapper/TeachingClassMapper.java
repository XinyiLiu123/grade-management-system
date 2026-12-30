package com.jxust.grade.mapper;

import com.jxust.grade.entity.TeachingClass;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 教学班 Mapper
 */
public interface TeachingClassMapper {

    List<TeachingClass> selectPage(@Param("keyword") String keyword,
                                   @Param("semesterId") Long semesterId,
                                   @Param("teacherId") Long teacherId,
                                   @Param("classId") Long classId,
                                   @Param("status") Integer status,
                                   @Param("scoreStatus") Integer scoreStatus,
                                   @Param("offset") int offset,
                                   @Param("size") int size);

    long countPage(@Param("keyword") String keyword,
                   @Param("semesterId") Long semesterId,
                   @Param("teacherId") Long teacherId,
                   @Param("classId") Long classId,
                   @Param("status") Integer status,
                   @Param("scoreStatus") Integer scoreStatus);

    TeachingClass findById(@Param("id") Long id);

    List<TeachingClass> selectByTeacher(@Param("teacherId") Long teacherId, @Param("semesterId") Long semesterId);

    int insert(TeachingClass teachingClass);

    int update(TeachingClass teachingClass);

    int deleteById(@Param("id") Long id);

    int countByCode(@Param("classCode") String classCode, @Param("excludeId") Long excludeId);

    int countBySemester(@Param("semesterId") Long semesterId);

    int countByClass(@Param("classId") Long classId);

    int countByTeacher(@Param("teacherId") Long teacherId);

    int countByCourse(@Param("courseId") Long courseId);
}
