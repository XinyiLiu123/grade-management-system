package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.dto.ChangePasswordRequest;
import com.jxust.grade.dto.LoginRequest;
import com.jxust.grade.dto.LoginResponse;
import com.jxust.grade.entity.Student;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.entity.User;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.mapper.UserMapper;
import com.jxust.grade.security.JwtUtil;
import com.jxust.grade.security.LoginUser;
import com.jxust.grade.security.UserContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证服务：登录、当前用户、修改密码
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserMapper userMapper, StudentMapper studentMapper, TeacherMapper teacherMapper,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername().trim());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(403, "该账号已被禁用，请联系管理员");
        }

        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRole(), user.getRealName(), null);
        String extraInfo = "";
        if ("STUDENT".equals(user.getRole())) {
            Student student = studentMapper.findByUserId(user.getId());
            if (student == null) {
                throw new BusinessException(403, "学生档案不存在，请联系管理员");
            }
            Student detail = studentMapper.findById(student.getId());
            loginUser.setRefId(detail.getId());
            extraInfo = detail.getMajorName() + " · " + detail.getClassName();
        } else if ("TEACHER".equals(user.getRole())) {
            Teacher teacher = teacherMapper.findByUserId(user.getId());
            if (teacher == null) {
                throw new BusinessException(403, "教师档案不存在，请联系管理员");
            }
            Teacher detail = teacherMapper.findById(teacher.getId());
            loginUser.setRefId(detail.getId());
            extraInfo = detail.getCollegeName() + " · " + detail.getTitle();
        } else {
            extraInfo = "教务管理员";
        }

        userMapper.updateLastLogin(user.getId());
        String token = jwtUtil.createToken(loginUser);
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRealName(),
                user.getRole(), loginUser.getRefId(), extraInfo);
    }

    public LoginResponse current() {
        LoginUser loginUser = UserContext.require();
        String extraInfo = "";
        if ("STUDENT".equals(loginUser.getRole()) && loginUser.getRefId() != null) {
            Student detail = studentMapper.findById(loginUser.getRefId());
            if (detail != null) {
                extraInfo = detail.getMajorName() + " · " + detail.getClassName();
            }
        } else if ("TEACHER".equals(loginUser.getRole()) && loginUser.getRefId() != null) {
            Teacher detail = teacherMapper.findById(loginUser.getRefId());
            if (detail != null) {
                extraInfo = detail.getCollegeName() + " · " + detail.getTitle();
            }
        } else {
            extraInfo = "教务管理员";
        }
        return new LoginResponse(null, loginUser.getId(), loginUser.getUsername(),
                loginUser.getRealName(), loginUser.getRole(), loginUser.getRefId(), extraInfo);
    }

    public void changePassword(ChangePasswordRequest request) {
        LoginUser loginUser = UserContext.require();
        User user = userMapper.findById(loginUser.getId());
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (request.getOldPassword().equals(request.getNewPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        userMapper.updatePassword(user.getId(), passwordEncoder.encode(request.getNewPassword()));
    }
}
