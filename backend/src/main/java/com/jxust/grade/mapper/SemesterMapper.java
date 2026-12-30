package com.jxust.grade.mapper;

import com.jxust.grade.entity.Semester;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学期 Mapper
 */
public interface SemesterMapper {

    List<Semester> selectAll();

    Semester findById(@Param("id") Long id);

    Semester findCurrent();

    int insert(Semester semester);

    int update(Semester semester);

    int deleteById(@Param("id") Long id);

    int clearCurrent(@Param("excludeId") Long excludeId);

    int countByName(@Param("name") String name, @Param("excludeId") Long excludeId);
}
