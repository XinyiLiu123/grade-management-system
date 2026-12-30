package com.jxust.grade.mapper;

import com.jxust.grade.entity.Clazz;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 班级 Mapper
 */
public interface ClazzMapper {

    List<Clazz> selectList(@Param("keyword") String keyword,
                           @Param("majorId") Long majorId,
                           @Param("collegeId") Long collegeId);

    List<Clazz> selectByMajor(@Param("majorId") Long majorId);

    Clazz findById(@Param("id") Long id);

    int insert(Clazz clazz);

    int update(Clazz clazz);

    int deleteById(@Param("id") Long id);

    int countByNo(@Param("classNo") String classNo, @Param("excludeId") Long excludeId);

    int countStudents(@Param("classId") Long classId);
}
