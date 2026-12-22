package com.AI_investigator.dto;

import com.AI_investigator.dto.enums.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class PaymentsDTO {

    private Long id;

    private String email;

    private String paymentId;

    private BigDecimal amount;

    private BigDecimal discountAmount;

    private PaymentStatus paymentStatus;

    private String sessionID;

    private String idempotencyKey;
}
