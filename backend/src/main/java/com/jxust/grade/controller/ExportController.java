package com.jxust.grade.controller;

import com.jxust.grade.annotation.RequireRole;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.security.LoginUser;
import com.jxust.grade.security.UserContext;
import com.jxust.grade.service.ExcelService;
import com.jxust.grade.service.TeachingClassService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Excel 导出接口
 */
@RestController
@RequestMapping("/api/export")
public class ExportController {

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ExcelService excelService;
    private final TeachingClassService teachingClassService;

    public ExportController(ExcelService excelService, TeachingClassService teachingClassService) {
        this.excelService = excelService;
        this.teachingClassService = teachingClassService;
    }

    /** 导出教学班成绩表 */
    @GetMapping("/teaching-class/{id}")
    @RequireRole({"ADMIN", "TEACHER"})
    public ResponseEntity<byte[]> exportTeachingClass(@PathVariable Long id) throws IOException {
        LoginUser user = UserContext.require();
        TeachingClass tc = teachingClassService.get(id);
        if ("TEACHER".equals(user.getRole()) && !tc.getTeacherId().equals(user.getRefId())) {
            throw new BusinessException(403, "只能导出本人任教教学班的成绩");
        }
        byte[] data = excelService.exportTeachingClass(id);
        String fileName = tc.getCourseName() + "-成绩表.xlsx";
        return buildResponse(data, fileName);
    }

    /** 导出学生个人成绩单 */
    @GetMapping("/transcript/{studentId}")
    public ResponseEntity<byte[]> exportTranscript(@PathVariable Long studentId) throws IOException {
        LoginUser user = UserContext.require();
        if ("STUDENT".equals(user.getRole()) && !studentId.equals(user.getRefId())) {
            throw new BusinessException(403, "只能导出本人成绩单");
        }
        byte[] data = excelService.exportTranscript(studentId);
        return buildResponse(data, "学生成绩单.xlsx");
    }

    private ResponseEntity<byte[]> buildResponse(byte[] data, String fileName) {
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentType(XLSX)
                .contentLength(data.length)
                .body(data);
    }
}
