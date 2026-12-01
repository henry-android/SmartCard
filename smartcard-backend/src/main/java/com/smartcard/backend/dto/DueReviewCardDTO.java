package com.smartcard.backend.dto;

import java.util.Date;

public record DueReviewCardDTO(
        Integer id,
        String term,
        String definition,
        String imageUrl,
        Integer deckId,
        String deckTitle,
        String subject,
        Date nextReview,
        Integer intervalDays) {
}
