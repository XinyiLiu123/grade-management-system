package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 统计分析 Mapper（多表聚合查询）
 */
public interface StatMapper {

    /** 管理员首页总览 */
    Map<String, Object> overview();

    /** 各学院平均分与及格率 */
    List<Map<String, Object>> collegeAverage();

    /** 各学期平均分与及格率趋势 */
    List<Map<String, Object>> semesterTrend();

    /** 成绩分段分布 */
    List<Map<String, Object>> scoreDistribution(@Param("teachingClassId") Long teachingClassId);

    /** 课程性质平均分 */
    List<Map<String, Object>> courseTypeAverage();

    /** 单个教学班统计 */
    Map<String, Object> teachingClassStat(@Param("teachingClassId") Long teachingClassId);

    /** 学生学业总览 */
    Map<String, Object> studentSummary(@Param("studentId") Long studentId);

    /** 学生各学期绩点趋势 */
    List<Map<String, Object>> studentTermGpa(@Param("studentId") Long studentId);

    /** 班级排名（按学期） */
    List<Map<String, Object>> classRanking(@Param("semesterId") Long semesterId,
                                           @Param("classId") Long classId);

    /** 教师工作量概览 */
    Map<String, Object> teacherOverview(@Param("teacherId") Long teacherId);
}
