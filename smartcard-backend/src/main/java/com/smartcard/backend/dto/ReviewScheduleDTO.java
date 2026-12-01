package com.smartcard.backend.dto;

import java.util.Date;

public record ReviewScheduleDTO(Date nextReview, Integer intervalDays, Float easeFactor) {
}
