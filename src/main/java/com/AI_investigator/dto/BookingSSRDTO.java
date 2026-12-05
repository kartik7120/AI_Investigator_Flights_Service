package com.AI_investigator.dto;

import java.math.BigDecimal;

public record BookingSSRDTO(
        Long id,
        Long ssrId,
        String ssrName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice,
        String ssrPaymentId
) {
}