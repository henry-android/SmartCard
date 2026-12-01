package com.smartcard.backend.service;

import com.smartcard.backend.dto.DueReviewCardDTO;
import com.smartcard.backend.dto.ReviewScheduleDTO;
import com.smartcard.backend.entity.Deck;
import com.smartcard.backend.entity.Flashcard;
import com.smartcard.backend.entity.SpacedRepetition;
import com.smartcard.backend.entity.User;
import com.smartcard.backend.repositories.FlashcardRepository;
import com.smartcard.backend.repositories.SpacedRepetitionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class SpacedRepetitionService {
    private static final float MIN_EASE_FACTOR = 1.3f;
    private static final int MAX_INTERVAL_DAYS = 3650;

    @Autowired
    private SpacedRepetitionRepository spacedRepetitionRepository;

    @Autowired
    private FlashcardRepository flashcardRepository;

    @Transactional(readOnly = true)
    public List<DueReviewCardDTO> getDueCards(User user) {
        return spacedRepetitionRepository
                .findByUser_IdAndNextReviewLessThanEqualOrderByNextReviewAsc(user.getId(), new Date())
                .stream()
                .filter(repetition -> canStudy(user, repetition.getFlashcard().getDeck()))
                .map(this::toDueReviewCard)
                .toList();
    }

    @Transactional(readOnly = true)
    public long countDueCards(User user) {
        return spacedRepetitionRepository.countDueForUser(user.getId(), new Date());
    }

    @Transactional
    public Optional<ReviewScheduleDTO> reviewCard(User user, Integer flashcardId, String rating) {
        Optional<Flashcard> flashcardOptional = flashcardRepository.findById(flashcardId);
        if (flashcardOptional.isEmpty() || !canStudy(user, flashcardOptional.get().getDeck())) {
            return Optional.empty();
        }

        String normalizedRating = rating == null ? "" : rating.trim().toUpperCase(Locale.ROOT);
        if (!List.of("AGAIN", "HARD", "GOOD", "EASY").contains(normalizedRating)) {
            throw new IllegalArgumentException("Rating must be AGAIN, HARD, GOOD, or EASY.");
        }

        Flashcard flashcard = flashcardOptional.get();
        SpacedRepetition repetition = spacedRepetitionRepository
                .findFirstByUser_IdAndFlashcard_Id(user.getId(), flashcardId)
                .orElseGet(SpacedRepetition::new);

        int previousInterval = repetition.getIntervalDays() == null ? 0 : repetition.getIntervalDays();
        float easeFactor = repetition.getEaseFactor() == null ? 2.5f : repetition.getEaseFactor();
        int nextInterval;
        long delayMillis;

        switch (normalizedRating) {
            case "AGAIN" -> {
                nextInterval = 0;
                delayMillis = 10 * 60 * 1000L;
                easeFactor = Math.max(MIN_EASE_FACTOR, easeFactor - 0.2f);
            }
            case "HARD" -> {
                nextInterval = previousInterval < 1 ? 1 : Math.min(MAX_INTERVAL_DAYS, Math.max(1, Math.round(previousInterval * 1.2f)));
                delayMillis = nextInterval * 24L * 60 * 60 * 1000;
                easeFactor = Math.max(MIN_EASE_FACTOR, easeFactor - 0.15f);
            }
            case "EASY" -> {
                nextInterval = previousInterval < 1 ? 4 : Math.min(MAX_INTERVAL_DAYS, Math.max(1, Math.round(previousInterval * easeFactor * 1.3f)));
                delayMillis = nextInterval * 24L * 60 * 60 * 1000;
                easeFactor += 0.15f;
            }
            default -> {
                nextInterval = previousInterval < 1 ? 3 : Math.min(MAX_INTERVAL_DAYS, Math.max(1, Math.round(previousInterval * easeFactor)));
                delayMillis = nextInterval * 24L * 60 * 60 * 1000;
            }
        }

        Date reviewedAt = new Date();
        repetition.setUser(user);
        repetition.setFlashcard(flashcard);
        repetition.setLastReviewed(reviewedAt);
        repetition.setNextReview(new Date(reviewedAt.getTime() + delayMillis));
        repetition.setIntervalDays(nextInterval);
        repetition.setEaseFactor(easeFactor);
        SpacedRepetition saved = spacedRepetitionRepository.save(repetition);
        return Optional.of(new ReviewScheduleDTO(
                saved.getNextReview(), saved.getIntervalDays(), saved.getEaseFactor()));
    }

    @Transactional
    public void removeSchedulesForFlashcard(Integer flashcardId) {
        spacedRepetitionRepository.deleteByFlashcard_Id(flashcardId);
    }

    private boolean canStudy(User user, Deck deck) {
        return deck != null && (Boolean.TRUE.equals(deck.getIsPublic())
                || (deck.getUser() != null && user.getId().equals(deck.getUser().getId())));
    }

    private DueReviewCardDTO toDueReviewCard(SpacedRepetition repetition) {
        Flashcard flashcard = repetition.getFlashcard();
        Deck deck = flashcard.getDeck();
        return new DueReviewCardDTO(
                flashcard.getId(),
                flashcard.getTerm(),
                flashcard.getDefinition(),
                flashcard.getImageUrl(),
                deck == null ? null : deck.getId(),
                deck == null ? "Bộ thẻ" : deck.getTitle(),
                deck == null ? "Khác" : deck.getSubject(),
                repetition.getNextReview(),
                repetition.getIntervalDays());
    }
}
