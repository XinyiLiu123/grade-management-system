package com.jxust.grade.mapper;

import com.jxust.grade.entity.College;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学院 Mapper
 */
public interface CollegeMapper {

    List<College> selectList(@Param("keyword") String keyword);

    College findById(@Param("id") Long id);

    int insert(College college);

    int update(College college);

    int deleteById(@Param("id") Long id);

    int countByNo(@Param("collegeNo") String collegeNo, @Param("excludeId") Long excludeId);

    int countMajors(@Param("collegeId") Long collegeId);
}
