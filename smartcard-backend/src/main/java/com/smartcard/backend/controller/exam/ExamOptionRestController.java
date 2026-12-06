package com.smartcard.backend.controller.exam;

import com.smartcard.backend.entity.User;
import com.smartcard.backend.entity.exam.Exam;
import com.smartcard.backend.entity.exam.ExamOption;
import com.smartcard.backend.dto.ApiDtos.ExamOptionRequest;
import com.smartcard.backend.dto.ApiDtos.ExamOptionResponse;
import com.smartcard.backend.service.exam.ExamOptionService;
import com.smartcard.backend.service.exam.ExamQuestionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exam-options")
public class ExamOptionRestController {
    @Autowired
    private ExamOptionService examOptionService;
    @Autowired
    private ExamQuestionService examQuestionService;

    @PostMapping
    public ResponseEntity<?> addOption(@Valid @RequestBody ExamOptionRequest request, HttpSession session) {
        Object sessionUser = session.getAttribute("loggedInUser");
        if (!(sessionUser instanceof User user)) {
            return ResponseEntity.status(401).body(Map.of("message", "Bạn cần đăng nhập."));
        }
        var question = examQuestionService.getById(request.questionId());
        if (question.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Exam exam = question.get().getExam();
        if (!user.getUsername().equals(exam.getCreatedBy())) {
            return ResponseEntity.status(403).body(Map.of("message", "Bạn không có quyền sửa đề thi này."));
        }
        ExamOption option = new ExamOption();
        option.setQuestion(question.get());
        option.setContent(request.content().trim());
        option.setCorrect(request.correct());
        return ResponseEntity.ok(ExamOptionResponse.from(examOptionService.addOption(option)));
    }

    @GetMapping("/by-question/{questionId}")
    public ResponseEntity<?> getOptionsByQuestion(@PathVariable Long questionId, HttpSession session) {
        var question = examQuestionService.getById(questionId);
        if (question.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Object sessionUser = session.getAttribute("loggedInUser");
        boolean isOwner = sessionUser instanceof User user
                && user.getUsername().equals(question.get().getExam().getCreatedBy());
        if (!isOwner) {
            return ResponseEntity.status(403).body(Map.of("message", "Chỉ chủ đề thi mới được xem đáp án."));
        }
        List<ExamOptionResponse> options = examOptionService.getOptionsByQuestion(question.get()).stream()
                .map(ExamOptionResponse::from)
                .toList();
        return ResponseEntity.ok(options);
    }
}