package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.dto.TeacherForm;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.entity.User;
import com.jxust.grade.mapper.CollegeMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import com.jxust.grade.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 教师管理（同时维护登录账号）
 */
@Service
public class TeacherService {

    private final TeacherMapper teacherMapper;
    private final UserMapper userMapper;
    private final CollegeMapper collegeMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final PasswordEncoder passwordEncoder;

    public TeacherService(TeacherMapper teacherMapper, UserMapper userMapper, CollegeMapper collegeMapper,
                          TeachingClassMapper teachingClassMapper, PasswordEncoder passwordEncoder) {
        this.teacherMapper = teacherMapper;
        this.userMapper = userMapper;
        this.collegeMapper = collegeMapper;
        this.teachingClassMapper = teachingClassMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public PageResult<Teacher> page(String keyword, Long collegeId, int page, int size) {
        long total = teacherMapper.countPage(keyword, collegeId);
        List<Teacher> list = total == 0 ? List.of()
                : teacherMapper.selectPage(keyword, collegeId, (page - 1) * size, size);
        return new PageResult<>(total, list);
    }

    public List<Teacher> listAll() {
        return teacherMapper.selectAll();
    }

    public Teacher get(Long id) {
        Teacher teacher = teacherMapper.findById(id);
        if (teacher == null) {
            throw new BusinessException("教师不存在");
        }
        return teacher;
    }

    @Transactional
    public void create(TeacherForm form) {
        if (teacherMapper.countByTeacherNo(form.getTeacherNo().trim(), null) > 0) {
            throw new BusinessException("工号已存在");
        }
        String username = StringUtils.hasText(form.getUsername()) ? form.getUsername().trim() : form.getTeacherNo().trim();
        if (userMapper.countByUsername(username) > 0) {
            throw new BusinessException("登录账号已存在");
        }
        if (collegeMapper.findById(form.getCollegeId()) == null) {
            throw new BusinessException("请选择有效的所属学院");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(
                StringUtils.hasText(form.getPassword()) ? form.getPassword() : "123456"));
        user.setRole("TEACHER");
        user.setRealName(form.getName());
        user.setStatus(1);
        userMapper.insert(user);

        Teacher teacher = new Teacher();
        teacher.setUserId(user.getId());
        teacher.setTeacherNo(form.getTeacherNo().trim());
        teacher.setName(form.getName());
        teacher.setGender(form.getGender());
        teacher.setCollegeId(form.getCollegeId());
        teacher.setTitle(form.getTitle());
        teacher.setPhone(form.getPhone());
        teacherMapper.insert(teacher);
    }

    @Transactional
    public void update(TeacherForm form) {
        if (form.getId() == null) {
            throw new BusinessException("教师ID不能为空");
        }
        Teacher exists = get(form.getId());
        if (collegeMapper.findById(form.getCollegeId()) == null) {
            throw new BusinessException("请选择有效的所属学院");
        }
        exists.setName(form.getName());
        exists.setGender(form.getGender());
        exists.setCollegeId(form.getCollegeId());
        exists.setTitle(form.getTitle());
        exists.setPhone(form.getPhone());
        teacherMapper.update(exists);
    }

    @Transactional
    public void delete(Long id) {
        Teacher teacher = get(id);
        if (teachingClassMapper.countByTeacher(id) > 0) {
            throw new BusinessException("该教师已有开课记录，无法删除");
        }
        teacherMapper.deleteById(id);
        userMapper.deleteById(teacher.getUserId());
    }

    public void resetPassword(Long id) {
        Teacher teacher = get(id);
        userMapper.updatePassword(teacher.getUserId(), passwordEncoder.encode("123456"));
    }
}
