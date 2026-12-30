package com.jxust.grade.mapper;

import com.jxust.grade.entity.Major;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 专业 Mapper
 */
public interface MajorMapper {

    List<Major> selectList(@Param("keyword") String keyword, @Param("collegeId") Long collegeId);

    Major findById(@Param("id") Long id);

    int insert(Major major);

    int update(Major major);

    int deleteById(@Param("id") Long id);

    int countByNo(@Param("majorNo") String majorNo, @Param("excludeId") Long excludeId);

    int countClasses(@Param("majorId") Long majorId);
}
