package com.jxust.grade;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 大学成绩管理系统 启动类
 *
 * @author JavaWeb 课程设计
 */
@SpringBootApplication
@MapperScan("com.jxust.grade.mapper")
public class GradeManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(GradeManagementApplication.class, args);
    }

    /**
     * 密码加密器：BCrypt（自带随机盐，同一明文每次加密结果不同）
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
