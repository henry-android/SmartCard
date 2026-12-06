package com.smartcard.backend.controller.Admin;

import com.smartcard.backend.entity.exam.Exam;
import com.smartcard.backend.entity.User;
import com.smartcard.backend.dto.ApiDtos.ExamRequest;
import com.smartcard.backend.dto.ApiDtos.ExamResponse;
import com.smartcard.backend.service.exam.ExamService;
import com.smartcard.backend.util.PermissionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/exams")
public class ExamAdminController {
    @Autowired
    private ExamService examService;
    @Autowired
    private PermissionUtils permissionUtils;

    @GetMapping
    public List<ExamResponse> getAllExams() {
        return examService.getPublicExams().stream().map(ExamResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ExamResponse getExamById(@PathVariable Long id) {
        Optional<Exam> exam = examService.getExamById(id);
        return exam.map(ExamResponse::from).orElse(null);
    }

    @PostMapping
    public ExamResponse createExam(@Valid @RequestBody ExamRequest request) {
        return ExamResponse.from(examService.createExam(toExam(request)));
    }

    @PutMapping("/{id}")
    public ExamResponse updateExam(@PathVariable Long id, @Valid @RequestBody ExamRequest request) {
        Exam exam = toExam(request);
        exam.setId(id);
        return ExamResponse.from(examService.createExam(exam));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExam(@PathVariable Long id, HttpSession session) {
        Object sessionUser = session.getAttribute("loggedInUser");
        if (!(sessionUser instanceof User user)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Bạn cần đăng nhập với tài khoản quản trị."));
        }
        if (!permissionUtils.isAdmin(user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Chỉ quản trị viên mới được xóa đề qua API quản trị."));
        }
        if (examService.getExamById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        examService.deleteExam(id);
        return ResponseEntity.noContent().build();
    }

    private Exam toExam(ExamRequest request) {
        Exam exam = new Exam();
        exam.setTitle(request.title().trim());
        exam.setDescription(request.description());
        exam.setDuration(request.duration());
        exam.setPublic(request.isPublic());
        return exam;
    }
}