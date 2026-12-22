package com.AI_investigator.model;

import jakarta.persistence.*;
import jakarta.ws.rs.DefaultValue;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "booking_ssrs")
@Getter
@Setter
@NoArgsConstructor
public class BookingSSR {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private BookingConfirmed booking;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ssr_id", nullable = false)
    private SSR ssr;

    @Column(name = "quantity", nullable = false)
    @DefaultValue("1")
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "ssr_payment_id", nullable = false)
    private BigDecimal ssrPaymentID;
}
