package com.AI_investigator.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "flight_bookings",
        indexes = {
                @Index(name = "idx_booking_user_id", columnList = "user_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class BookingConfirmed {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "pnr", unique = true, length = 6)
    private String pnr;

    // Customer details

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "customer_first_name", nullable = false)
    private String customerFirstName;

    @Column(name = "customer_last_name")
    private String customerLastName;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Column(name = "customer_phone", nullable = false)
    private String customerPhone;

    @Column(name = "idempotent_key", nullable = false, unique = true)
    private String idempotentKey;

    // Flight and seat references

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @OneToMany(
            mappedBy = "booking",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<BookingSeat> bookingSeats = new ArrayList<>();
    // Payment details

    @Column(name = "payment_id", unique = true)
    private String paymentId;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "INR";

    // Booking status

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    // Purchased SSRs

    @OneToMany(
            mappedBy = "booking",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<BookingSSR> bookingSsrs = new ArrayList<>();


    // Timestamps

    public void addSSR(BookingSSR bookingSSR) {
        bookingSsrs.add(bookingSSR);
        bookingSSR.setBooking(this);
    }

    public void removeSSR(BookingSSR bookingSSR) {
        bookingSsrs.remove(bookingSSR);
        bookingSSR.setBooking(null);
    }

    public void addSeat(BookingSeat bookingSeat) {
        bookingSeats.add(bookingSeat);
        bookingSeat.setBooking(this);
    }

    public void removeSeat(BookingSeat bookingSeat) {
        bookingSeats.remove(bookingSeat);
        bookingSeat.setBooking(null);
    }
}
