package com.AI_investigator.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

public record PaymentFlightDTO(
        Long id,
        String name,
        BigDecimal price
) {
}
