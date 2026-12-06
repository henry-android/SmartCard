package com.smartcard.backend.dto;

import java.time.LocalDateTime;
import java.util.Date;

import com.smartcard.backend.entity.Deck;
import com.smartcard.backend.entity.Flashcard;
import com.smartcard.backend.entity.Quiz;
import com.smartcard.backend.entity.QuizQuestion;
import com.smartcard.backend.entity.User;
import com.smartcard.backend.entity.exam.Exam;
import com.smartcard.backend.entity.exam.ExamAttempt;
import com.smartcard.backend.entity.exam.ExamAttemptAnswer;
import com.smartcard.backend.entity.exam.ExamOption;
import com.smartcard.backend.entity.exam.ExamQuestion;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record UserCreateRequest(
            @NotBlank @Size(max = 100) String username,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 8, max = 72) String password) {
    }

    public record UserResponse(
            Integer id,
            String username,
            String displayName,
            String email,
            String avatarUrl,
            Date createdAt,
            Boolean enabled,
            String role) {
        public static UserResponse from(User user) {
            return new UserResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getDisplayName(),
                    user.getEmail(),
                    user.getAvatarUrl(),
                    user.getCreatedAt(),
                    user.getEnabled(),
                    user.getRole() == null ? null : user.getRole().getName().toString());
        }
    }

    public record UserSummary(Integer id, String username, String displayName) {
        public static UserSummary from(User user) {
            return user == null ? null : new UserSummary(user.getId(), user.getUsername(), user.getDisplayName());
        }
    }

    public record DeckRequest(
            @NotBlank @Size(max = 30) String title,
            @Size(max = 10000) String description,
            @Size(max = 1000) String subject,
            Boolean isPublic) {
    }

    public record DeckResponse(
            Integer id,
            String title,
            String description,
            String subject,
            UserSummary user,
            Boolean isPublic,
            Date createdAt) {
        public static DeckResponse from(Deck deck) {
            return new DeckResponse(
                    deck.getId(),
                    deck.getTitle(),
                    deck.getDescription(),
                    deck.getSubject(),
                    UserSummary.from(deck.getUser()),
                    deck.getIsPublic(),
                    deck.getCreatedAt());
        }
    }

    public record FlashcardRequest(
            @NotBlank @Size(max = 10000) String term,
            @NotBlank @Size(max = 10000) String definition,
            @Size(max = 2048) String imageUrl) {
    }

    public record FlashcardResponse(
            Integer id,
            String term,
            String definition,
            String imageUrl,
            Date createdAt) {
        public static FlashcardResponse from(Flashcard card) {
            return new FlashcardResponse(
                    card.getId(), card.getTerm(), card.getDefinition(), card.getImageUrl(), card.getCreatedAt());
        }
    }

    public record QuizRequest(
            @NotNull @Positive Integer userId,
            @NotNull @Positive Integer deckId) {
    }

    public record QuizResponse(
            Integer id,
            Integer userId,
            Integer deckId,
            Integer correctAnswers,
            Integer totalQuestions,
            Float score,
            Date createdAt) {
        public static QuizResponse from(Quiz quiz) {
            return new QuizResponse(
                    quiz.getId(),
                    quiz.getUser() == null ? null : quiz.getUser().getId(),
                    quiz.getDeck() == null ? null : quiz.getDeck().getId(),
                    quiz.getCorrectAnswers(),
                    quiz.getTotalQuestions(),
                    quiz.getScore(),
                    quiz.getCreatedAt());
        }
    }

    public record QuizQuestionRequest(
            @NotNull @Positive Integer flashcardId,
            @NotBlank @Size(max = 10000) String questionText,
            @NotBlank @Size(max = 10000) String correctAnswer) {
    }

    public record QuizQuestionResponse(
            Integer id,
            Integer flashcardId,
            String questionText,
            String correctAnswer) {
        public static QuizQuestionResponse from(QuizQuestion question) {
            return new QuizQuestionResponse(
                    question.getId(),
                    question.getFlashcard() == null ? null : question.getFlashcard().getId(),
                    question.getQuestionText(),
                    question.getCorrectAnswer());
        }
    }

    public record ExamRequest(
            @NotBlank @Size(max = 255) String title,
            @Size(max = 10000) String description,
            @Positive int duration,
            boolean isPublic) {
    }

    public record ExamResponse(
            Long id,
            String title,
            String description,
            String code,
            int duration,
            boolean isPublic,
            String createdBy,
            LocalDateTime createdAt,
            int totalQuestions,
            int totalAttempts) {
        public static ExamResponse from(Exam exam) {
            return new ExamResponse(
                    exam.getId(),
                    exam.getTitle(),
                    exam.getDescription(),
                    exam.getCode(),
                    exam.getDuration(),
                    exam.isPublic(),
                    exam.getCreatedBy(),
                    exam.getCreatedAt(),
                    exam.getTotalQuestions(),
                    exam.getTotalAttempts());
        }
    }

    public record ExamSummary(Long id, String title) {
        public static ExamSummary from(Exam exam) {
            return exam == null ? null : new ExamSummary(exam.getId(), exam.getTitle());
        }
    }

    public record ExamQuestionRequest(
            @NotNull @Positive Long examId,
            @NotBlank @Size(max = 10000) String content,
            @Size(max = 10000) String explanation,
            @Positive int questionOrder) {
    }

    public record ExamQuestionResponse(
            Long id,
            ExamSummary exam,
            String content,
            String explanation,
            int questionOrder) {
        public static ExamQuestionResponse from(ExamQuestion question) {
            return new ExamQuestionResponse(
                    question.getId(),
                    ExamSummary.from(question.getExam()),
                    question.getContent(),
                    question.getExplanation(),
                    question.getQuestionOrder());
        }
    }

    public record ExamOptionRequest(
            @NotNull @Positive Long questionId,
            @NotBlank @Size(max = 10000) String content,
            boolean correct) {
    }

    public record ExamOptionResponse(
            Long id,
            Long questionId,
            String content,
            boolean correct) {
        public static ExamOptionResponse from(ExamOption option) {
            return new ExamOptionResponse(
                    option.getId(),
                    option.getQuestion() == null ? null : option.getQuestion().getId(),
                    option.getContent(),
                    option.isCorrect());
        }
    }

    public record ExamAttemptAnswerRequest(
            @NotNull @Positive Long attemptId,
            @NotNull @Positive Long questionId,
            @NotNull @Positive Long selectedOptionId) {
    }

    public record ExamAttemptResponse(
            Long id,
            ExamSummary exam,
            String userId,
            LocalDateTime startedAt,
            LocalDateTime submittedAt,
            int score,
            int correctCount,
            Integer remainingTime,
            Integer totalQuestions) {
        public static ExamAttemptResponse from(ExamAttempt attempt) {
            return new ExamAttemptResponse(
                    attempt.getId(),
                    ExamSummary.from(attempt.getExam()),
                    attempt.getUserId(),
                    attempt.getStartedAt(),
                    attempt.getSubmittedAt(),
                    attempt.getScore(),
                    attempt.getCorrectCount(),
                    attempt.getRemainingTime(),
                    attempt.getTotalQuestions());
        }
    }

    public record ExamAttemptAnswerResponse(
            Long id,
            Long attemptId,
            Long questionId,
            Long selectedOptionId,
            Long correctOptionId,
            boolean correct) {
        public static ExamAttemptAnswerResponse from(ExamAttemptAnswer answer) {
            return new ExamAttemptAnswerResponse(
                    answer.getId(),
                    answer.getAttempt() == null ? null : answer.getAttempt().getId(),
                    answer.getQuestion() == null ? null : answer.getQuestion().getId(),
                    answer.getSelectedOption() == null ? null : answer.getSelectedOption().getId(),
                    answer.getCorrectOption() == null ? null : answer.getCorrectOption().getId(),
                    answer.isCorrect());
        }
    }
}
