package com.AI_investigator.dto;

import com.AI_investigator.model.BookingConfirmed;
import com.AI_investigator.model.BookingSSR;
import com.AI_investigator.model.BookingSeat;

import java.util.List;

public record BookingConfirmDTO(
        BookingConfirmed booking,
        List<BookingSSR> ssrs,
        List<BookingSeat> seats
) {
}
