package com.AI_investigator.dto;

import com.AI_investigator.model.BookingConfirmed;
import com.AI_investigator.model.BookingSSR;

public record BookingConfirmDTO(
        BookingConfirmed booking,
        BookingSSR[] ssrs
) {
}
