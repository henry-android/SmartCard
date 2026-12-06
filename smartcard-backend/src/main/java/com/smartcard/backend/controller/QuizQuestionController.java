package com.smartcard.backend.controller;

import com.smartcard.backend.entity.QuizQuestion;
import com.smartcard.backend.entity.Flashcard;
import com.smartcard.backend.dto.ApiDtos.QuizQuestionRequest;
import com.smartcard.backend.dto.ApiDtos.QuizQuestionResponse;
import com.smartcard.backend.service.QuizQuestionService;
import com.smartcard.backend.service.FlashcardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/quiz-questions")
public class QuizQuestionController {
    @Autowired
    private QuizQuestionService quizQuestionService;
    @Autowired
    private FlashcardService flashcardService;

    @GetMapping
    public List<QuizQuestionResponse> getAllQuizQuestions() {
        return quizQuestionService.getAllQuizQuestions().stream().map(QuizQuestionResponse::from).toList();
    }

    @GetMapping("/{id}")
    public Optional<QuizQuestionResponse> getQuizQuestionById(@PathVariable Integer id) {
        return quizQuestionService.getQuizQuestionById(id).map(QuizQuestionResponse::from);
    }

    @PostMapping
    public QuizQuestionResponse createQuizQuestion(@Valid @RequestBody QuizQuestionRequest request) {
        Flashcard flashcard = flashcardService.getFlashcardById(request.flashcardId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy thẻ."));
        QuizQuestion quizQuestion = new QuizQuestion();
        quizQuestion.setFlashcard(flashcard);
        quizQuestion.setQuestionText(request.questionText());
        quizQuestion.setCorrectAnswer(request.correctAnswer());
        return QuizQuestionResponse.from(quizQuestionService.saveQuizQuestion(quizQuestion));
    }

    @DeleteMapping("/{id}")
    public void deleteQuizQuestion(@PathVariable Integer id) {
        quizQuestionService.deleteQuizQuestion(id);
    }
} 