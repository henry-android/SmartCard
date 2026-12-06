package com.smartcard.backend.controller;

import com.smartcard.backend.entity.Quiz;
import com.smartcard.backend.entity.User;
import com.smartcard.backend.entity.Deck;
import com.smartcard.backend.dto.ApiDtos.QuizRequest;
import com.smartcard.backend.dto.ApiDtos.QuizResponse;
import com.smartcard.backend.service.QuizService;
import com.smartcard.backend.service.UserService;
import com.smartcard.backend.service.DeckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {
    @Autowired
    private QuizService quizService;
    @Autowired
    private UserService userService;
    @Autowired
    private DeckService deckService;

    @GetMapping
    public List<QuizResponse> getAllQuizzes() {
        return quizService.getAllQuizzes().stream().map(QuizResponse::from).toList();
    }

    @GetMapping("/{id}")
    public Optional<QuizResponse> getQuizById(@PathVariable Integer id) {
        return quizService.getQuizById(id).map(QuizResponse::from);
    }

    @PostMapping
    public QuizResponse createQuiz(@Valid @RequestBody QuizRequest request) {
        User user = userService.findById(request.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng."));
        Deck deck = deckService.getDeckById(request.deckId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bộ thẻ."));
        Quiz quiz = new Quiz();
        quiz.setUser(user);
        quiz.setDeck(deck);
        quiz.setCorrectAnswers(0);
        quiz.setTotalQuestions(0);
        quiz.setScore(0f);
        quiz.setCreatedAt(new java.util.Date());
        return QuizResponse.from(quizService.saveQuiz(quiz));
    }

    @DeleteMapping("/{id}")
    public void deleteQuiz(@PathVariable Integer id) {
        quizService.deleteQuiz(id);
    }
} 