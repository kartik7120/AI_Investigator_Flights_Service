package com.AI_investigator.dto;

public record BookingSuccessEvent(String eventId,
                                  String paymentId,
                                  String idempotencyKey) {
}
