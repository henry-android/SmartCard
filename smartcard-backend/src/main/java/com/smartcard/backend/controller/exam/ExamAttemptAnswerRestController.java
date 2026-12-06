package com.smartcard.backend.controller.exam;

import com.smartcard.backend.entity.User;
import com.smartcard.backend.entity.exam.ExamAttemptAnswer;
import com.smartcard.backend.entity.exam.ExamAttempt;
import com.smartcard.backend.entity.exam.ExamOption;
import com.smartcard.backend.entity.exam.ExamQuestion;
import com.smartcard.backend.dto.ApiDtos.ExamAttemptAnswerRequest;
import com.smartcard.backend.dto.ApiDtos.ExamAttemptAnswerResponse;
import com.smartcard.backend.service.exam.ExamAttemptAnswerService;
import com.smartcard.backend.service.exam.ExamAttemptService;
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
@RequestMapping("/api/exam-attempt-answers")
public class ExamAttemptAnswerRestController {
    @Autowired
    private ExamAttemptAnswerService examAttemptAnswerService;
    @Autowired
    private ExamAttemptService examAttemptService;
    @Autowired
    private ExamQuestionService examQuestionService;
    @Autowired
    private ExamOptionService examOptionService;

    @PostMapping
    public ResponseEntity<?> saveAnswer(
            @Valid @RequestBody ExamAttemptAnswerRequest request,
            HttpSession session) {
        Object sessionUser = session.getAttribute("loggedInUser");
        if (!(sessionUser instanceof User user)) {
            return ResponseEntity.status(401).body(Map.of("message", "Bạn cần đăng nhập."));
        }
        var attempt = examAttemptService.getById(request.attemptId());
        var question = examQuestionService.getById(request.questionId());
        var option = examOptionService.getById(request.selectedOptionId());
        if (attempt.isEmpty() || question.isEmpty() || option.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        ExamAttempt examAttempt = attempt.get();
        ExamQuestion examQuestion = question.get();
        ExamOption selectedOption = option.get();
        if (!user.getUsername().equals(examAttempt.getUserId())) {
            return ResponseEntity.status(403).body(Map.of("message", "Bạn không có quyền sửa câu trả lời này."));
        }
        if (examAttempt.getSubmittedAt() != null
                || !examAttempt.getExam().getId().equals(examQuestion.getExam().getId())
                || !examQuestion.getId().equals(selectedOption.getQuestion().getId())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Câu trả lời không thuộc bài thi đang làm."));
        }
        ExamAttemptAnswer answer = new ExamAttemptAnswer();
        answer.setAttempt(examAttempt);
        answer.setQuestion(examQuestion);
        answer.setSelectedOption(selectedOption);
        answer.setCorrect(selectedOption.isCorrect());
        return ResponseEntity.ok(Map.of(
                "message", "Đã lưu câu trả lời.",
                "answer", ExamAttemptAnswerResponse.from(examAttemptAnswerService.saveAnswer(answer))));
    }

    @GetMapping("/by-attempt/{attemptId}")
    public ResponseEntity<?> getAnswersByAttempt(@PathVariable Long attemptId, HttpSession session) {
        Object sessionUser = session.getAttribute("loggedInUser");
        if (!(sessionUser instanceof User user)) {
            return ResponseEntity.status(401).body(Map.of("message", "Bạn cần đăng nhập."));
        }
        var attempt = examAttemptService.getById(attemptId);
        if (attempt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        ExamAttempt examAttempt = attempt.get();
        boolean isParticipant = user.getUsername().equals(examAttempt.getUserId());
        boolean isExamOwner = user.getUsername().equals(examAttempt.getExam().getCreatedBy());
        if (!isParticipant && !isExamOwner) {
            return ResponseEntity.status(403).body(Map.of("message", "Bạn không có quyền xem các câu trả lời này."));
        }
        if (examAttempt.getSubmittedAt() == null) {
            return ResponseEntity.status(403).body(Map.of("message", "Câu trả lời chỉ được xem sau khi nộp bài."));
        }
        List<ExamAttemptAnswerResponse> answers = examAttemptAnswerService.getAnswersByAttempt(examAttempt).stream()
                .map(ExamAttemptAnswerResponse::from)
                .toList();
        return ResponseEntity.ok(answers);
    }
}