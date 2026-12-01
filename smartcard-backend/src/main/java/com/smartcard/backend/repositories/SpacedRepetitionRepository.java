package com.smartcard.backend.repositories;

import com.smartcard.backend.entity.SpacedRepetition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface SpacedRepetitionRepository extends JpaRepository<SpacedRepetition, Integer> {
    List<SpacedRepetition> findByUser_IdAndNextReviewLessThanEqualOrderByNextReviewAsc(Integer userId, Date now);

    @Query("""
            SELECT COUNT(r) FROM SpacedRepetition r
            WHERE r.user.id = :userId
              AND r.nextReview <= :now
              AND (r.flashcard.deck.isPublic = true OR r.flashcard.deck.user.id = :userId)
            """)
    long countDueForUser(@Param("userId") Integer userId, @Param("now") Date now);

    Optional<SpacedRepetition> findFirstByUser_IdAndFlashcard_Id(Integer userId, Integer flashcardId);

    void deleteByFlashcard_Id(Integer flashcardId);
}
