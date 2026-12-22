package com.AI_investigator.Repo;

import com.AI_investigator.model.BookingConfirmed;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingConfirmedRepo extends JpaRepository<BookingConfirmed, Long> {
    BookingConfirmed findByPnr(String pnr);

    BookingConfirmed findByPaymentId(String paymentId);

    BookingConfirmed findByIdempotentKey(String idempotentKey);
}
