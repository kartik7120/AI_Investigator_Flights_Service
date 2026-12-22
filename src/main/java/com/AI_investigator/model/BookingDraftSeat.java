package com.AI_investigator.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@Table(name = "booking_draft_seat")
public class BookingDraftSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "draft_flight_id", nullable = false)
    public BookingDraftFlight draftFlight;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    public Seat seat;

    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal price;

    // getters and setters
}