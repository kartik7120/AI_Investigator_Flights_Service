package com.AI_investigator.dto;

public record BookingFailedDTO(String paymentID, String idempotentKey) {
}
