package com.AI_investigator.dto;

import java.math.BigDecimal;

public record PaymentSeatDTO(
        Long id,
        Integer price,
        String seatName
) {
}
