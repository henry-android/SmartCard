package com.smartcard.backend.controller;

import com.smartcard.backend.entity.User;
import com.smartcard.backend.service.SpacedRepetitionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/spaced-repetitions")
public class SpacedRepetitionController {
    @Autowired
    private SpacedRepetitionService spacedRepetitionService;

    public record ReviewRequest(@NotBlank String rating) {}

    @GetMapping("/due")
    public ResponseEntity<?> getDueCards(HttpSession session) {
        Object value = session.getAttribute("loggedInUser");
        if (!(value instanceof User user)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Vui lòng đăng nhập để xem thẻ đến hạn ôn."));
        }
        return ResponseEntity.ok(spacedRepetitionService.getDueCards(user));
    }

    @GetMapping("/due/count")
    public ResponseEntity<?> countDueCards(HttpSession session) {
        Object value = session.getAttribute("loggedInUser");
        if (!(value instanceof User user)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Vui lòng đăng nhập để xem lịch ôn."));
        }
        return ResponseEntity.ok(Map.of("count", spacedRepetitionService.countDueCards(user)));
    }

    @PostMapping("/{flashcardId}/review")
    public ResponseEntity<?> reviewCard(
            @PathVariable Integer flashcardId,
            @Valid @RequestBody ReviewRequest request,
            HttpSession session) {
        Object value = session.getAttribute("loggedInUser");
        if (!(value instanceof User user)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Vui lòng đăng nhập để lưu lịch ôn."));
        }

        try {
            var schedule = spacedRepetitionService.reviewCard(
                    user, flashcardId, request == null ? null : request.rating());
            if (schedule.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Không tìm thấy thẻ hoặc bạn không có quyền truy cập."));
            }
            return ResponseEntity.ok(schedule.get());
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
        }
    }
}
