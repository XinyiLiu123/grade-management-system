package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.dto.StudentForm;
import com.jxust.grade.entity.Clazz;
import com.jxust.grade.entity.Student;
import com.jxust.grade.entity.User;
import com.jxust.grade.mapper.ClazzMapper;
import com.jxust.grade.mapper.ScoreMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 学生管理（同时维护登录账号）
 */
@Service
public class StudentService {

    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    private final ClazzMapper clazzMapper;
    private final ScoreMapper scoreMapper;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentMapper studentMapper, UserMapper userMapper, ClazzMapper clazzMapper,
                          ScoreMapper scoreMapper, PasswordEncoder passwordEncoder) {
        this.studentMapper = studentMapper;
        this.userMapper = userMapper;
        this.clazzMapper = clazzMapper;
        this.scoreMapper = scoreMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public PageResult<Student> page(String keyword, Long classId, Long majorId, Long collegeId,
                                    String status, int page, int size) {
        long total = studentMapper.countPage(keyword, classId, majorId, collegeId, status);
        List<Student> list = total == 0 ? List.of()
                : studentMapper.selectPage(keyword, classId, majorId, collegeId, status, (page - 1) * size, size);
        return new PageResult<>(total, list);
    }

    public List<Student> listByClass(Long classId) {
        return studentMapper.selectByClass(classId);
    }

    public Student get(Long id) {
        Student student = studentMapper.findById(id);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        return student;
    }

    @Transactional
    public void create(StudentForm form) {
        if (studentMapper.countByStudentNo(form.getStudentNo().trim(), null) > 0) {
            throw new BusinessException("学号已存在");
        }
        String username = StringUtils.hasText(form.getUsername()) ? form.getUsername().trim() : form.getStudentNo().trim();
        if (userMapper.countByUsername(username) > 0) {
            throw new BusinessException("登录账号已存在");
        }
        Clazz clazz = clazzMapper.findById(form.getClassId());
        if (clazz == null) {
            throw new BusinessException("请选择有效的班级");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(
                StringUtils.hasText(form.getPassword()) ? form.getPassword() : "123456"));
        user.setRole("STUDENT");
        user.setRealName(form.getName());
        user.setStatus(1);
        userMapper.insert(user);

        Student student = new Student();
        student.setUserId(user.getId());
        student.setStudentNo(form.getStudentNo().trim());
        student.setName(form.getName());
        student.setGender(form.getGender());
        student.setClassId(form.getClassId());
        student.setEnrollYear(form.getEnrollYear() != null ? form.getEnrollYear() : clazz.getGrade());
        student.setPhone(form.getPhone());
        student.setEmail(form.getEmail());
        student.setStatus(StringUtils.hasText(form.getStatus()) ? form.getStatus() : "在读");
        studentMapper.insert(student);
    }

    @Transactional
    public void update(StudentForm form) {
        if (form.getId() == null) {
            throw new BusinessException("学生ID不能为空");
        }
        Student exists = get(form.getId());
        if (clazzMapper.findById(form.getClassId()) == null) {
            throw new BusinessException("请选择有效的班级");
        }
        exists.setName(form.getName());
        exists.setGender(form.getGender());
        exists.setClassId(form.getClassId());
        exists.setEnrollYear(form.getEnrollYear());
        exists.setPhone(form.getPhone());
        exists.setEmail(form.getEmail());
        exists.setStatus(form.getStatus());
        studentMapper.update(exists);

        User user = userMapper.findById(exists.getUserId());
        if (user != null && !form.getName().equals(user.getRealName())) {
            userMapper.updateRealName(user.getId(), form.getName());
        }
    }

    @Transactional
    public void delete(Long id) {
        Student student = get(id);
        if (scoreMapper.countByStudent(id) > 0) {
            throw new BusinessException("该学生已有成绩记录，无法删除（可改为“休学/毕业”状态）");
        }
        studentMapper.deleteById(id);
        userMapper.deleteById(student.getUserId());
    }

    /** 重置密码为默认值 123456 */
    public void resetPassword(Long id) {
        Student student = get(id);
        userMapper.updatePassword(student.getUserId(), passwordEncoder.encode("123456"));
    }
}
