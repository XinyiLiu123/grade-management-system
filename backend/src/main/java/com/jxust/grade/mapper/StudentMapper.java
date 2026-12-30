package com.jxust.grade.mapper;

import com.jxust.grade.entity.Student;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学生 Mapper
 */
public interface StudentMapper {

    List<Student> selectPage(@Param("keyword") String keyword,
                             @Param("classId") Long classId,
                             @Param("majorId") Long majorId,
                             @Param("collegeId") Long collegeId,
                             @Param("status") String status,
                             @Param("offset") int offset,
                             @Param("size") int size);

    long countPage(@Param("keyword") String keyword,
                   @Param("classId") Long classId,
                   @Param("majorId") Long majorId,
                   @Param("collegeId") Long collegeId,
                   @Param("status") String status);

    Student findById(@Param("id") Long id);

    Student findByUserId(@Param("userId") Long userId);

    Student findByStudentNo(@Param("studentNo") String studentNo);

    List<Student> selectByClass(@Param("classId") Long classId);

    int insert(Student student);

    int update(Student student);

    int deleteById(@Param("id") Long id);

    int countByStudentNo(@Param("studentNo") String studentNo, @Param("excludeId") Long excludeId);
}
