package com.AI_investigator.dto;

import com.AI_investigator.dto.enums.SSRType;

import java.math.BigDecimal;

public record PaymentSSRDTO(
        Long id,
        BigDecimal price,
        String ssrType
) {
}
