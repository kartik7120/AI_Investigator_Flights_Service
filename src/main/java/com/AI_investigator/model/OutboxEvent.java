package com.AI_investigator.model;

import com.AI_investigator.dto.OutboxEventStatus;
import jakarta.persistence.*;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.query.common.JoinType;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Slf4j
@Getter
@Setter
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long Id;

    @Column(unique = true, nullable = false)
    private String idempotentKey;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(referencedColumnName = "id", name = "booking_confirmed_id", unique = true)
    private BookingConfirmed bookingConfirmed;

    @Enumerated(value = EnumType.STRING)
    private OutboxEventStatus status;

    private LocalDateTime publishedAt;

    private int attempts;
}
