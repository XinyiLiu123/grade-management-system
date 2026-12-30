package com.jxust.grade.mapper;

import com.jxust.grade.entity.Score;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 成绩 Mapper
 */
public interface ScoreMapper {

    List<Score> selectByTeachingClass(@Param("teachingClassId") Long teachingClassId);

    List<Score> selectByStudent(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);

    Score findById(@Param("id") Long id);

    int update(Score score);

    /** 创建教学班时按行政班名单批量生成待录入记录 */
    int insertRosterByClass(@Param("teachingClassId") Long teachingClassId, @Param("classId") Long classId);

    /** 删除教学班时清理名单 */
    int deleteByTeachingClass(@Param("teachingClassId") Long teachingClassId);

    /** 统计已录入人数（平时与期末均不为空） */
    int countEntered(@Param("teachingClassId") Long teachingClassId);

    int countAll(@Param("teachingClassId") Long teachingClassId);

    /** 整班状态流转 */
    int updateStatusByTeachingClass(@Param("teachingClassId") Long teachingClassId,
                                    @Param("status") Integer status,
                                    @Param("submitTime") LocalDateTime submitTime,
                                    @Param("publishTime") LocalDateTime publishTime,
                                    @Param("remark") String remark);

    /** 学生已发布成绩数量（用于首页） */
    int countPublishedByStudent(@Param("studentId") Long studentId);

    /** 学生全部成绩记录数（用于删除校验） */
    int countByStudent(@Param("studentId") Long studentId);
}
