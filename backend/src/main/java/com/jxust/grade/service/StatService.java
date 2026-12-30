package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.mapper.ScoreMapper;
import com.jxust.grade.mapper.StatMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计分析服务
 */
@Service
public class StatService {

    private static final List<String> BUCKETS = List.of("90-100", "80-89", "70-79", "60-69", "60以下");

    private final StatMapper statMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final StudentMapper studentMapper;
    private final ScoreMapper scoreMapper;

    public StatService(StatMapper statMapper, TeachingClassMapper teachingClassMapper,
                       StudentMapper studentMapper, ScoreMapper scoreMapper) {
        this.statMapper = statMapper;
        this.teachingClassMapper = teachingClassMapper;
        this.studentMapper = studentMapper;
        this.scoreMapper = scoreMapper;
    }

    /** 管理员首页数据 */
    public Map<String, Object> dashboard() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("overview", statMapper.overview());
        result.put("collegeAverage", statMapper.collegeAverage());
        result.put("semesterTrend", statMapper.semesterTrend());
        result.put("distribution", fillDistribution(statMapper.scoreDistribution(null)));
        result.put("courseTypeAverage", statMapper.courseTypeAverage());
        return result;
    }

    /** 教学班成绩统计 */
    public Map<String, Object> teachingClassStat(Long teachingClassId) {
        TeachingClass tc = teachingClassMapper.findById(teachingClassId);
        if (tc == null) {
            throw new BusinessException("教学班不存在");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("teachingClass", tc);
        result.put("stat", statMapper.teachingClassStat(teachingClassId));
        result.put("distribution", fillDistribution(statMapper.scoreDistribution(teachingClassId)));
        return result;
    }

    /** 学生学业统计 */
    public Map<String, Object> studentStat(Long studentId) {
        if (studentMapper.findById(studentId) == null) {
            throw new BusinessException("学生不存在");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("student", studentMapper.findById(studentId));
        result.put("summary", statMapper.studentSummary(studentId));
        result.put("termGpa", statMapper.studentTermGpa(studentId));
        result.put("publishedCount", scoreMapper.countPublishedByStudent(studentId));
        return result;
    }

    /** 班级/学期排名 */
    public List<Map<String, Object>> classRanking(Long semesterId, Long classId) {
        List<Map<String, Object>> list = statMapper.classRanking(semesterId, classId);
        List<Map<String, Object>> ranked = new ArrayList<>(list.size());
        int index = 1;
        for (Map<String, Object> row : list) {
            Map<String, Object> item = new LinkedHashMap<>(row);
            item.put("rank", index++);
            ranked.add(item);
        }
        return ranked;
    }

    /** 教师首页数据 */
    public Map<String, Object> teacherOverview(Long teacherId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("overview", statMapper.teacherOverview(teacherId));
        result.put("teachingClasses", teachingClassMapper.selectByTeacher(teacherId, null));
        return result;
    }

    /** 按固定分数段顺序补全数据，缺失分段补 0，便于前端画图 */
    private List<Map<String, Object>> fillDistribution(List<Map<String, Object>> rows) {
        Map<String, Object> cache = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            cache.put(String.valueOf(row.get("name")), row.get("value"));
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (String bucket : BUCKETS) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", bucket);
            item.put("value", cache.getOrDefault(bucket, 0));
            result.add(item);
        }
        return result;
    }
}
