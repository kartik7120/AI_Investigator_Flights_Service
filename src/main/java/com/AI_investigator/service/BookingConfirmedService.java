package com.AI_investigator.service;

import com.AI_investigator.Repo.BookingConfirmedRepo;
import com.AI_investigator.model.BookingConfirmed;
import com.AI_investigator.model.BookingSSR;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;

@Slf4j
@Service
public class BookingConfirmedService {

    @Autowired
    private BookingConfirmedRepo bookingConfirmedRepo;

    private static final SecureRandom RANDOM = new SecureRandom();

    public boolean existsByPnr(String pnr) {

        return bookingConfirmedRepo.findByPnr(pnr) != null;
    }
 
    private static final String CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int PNR_LENGTH = 6;
    private static final int MAX_ATTEMPTS = 100;

    public String generatePNR() {

        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {

            StringBuilder pnr = new StringBuilder(PNR_LENGTH);

            for (int i = 0; i < PNR_LENGTH; i++) {
                int index = RANDOM.nextInt(CHARACTERS.length());
                pnr.append(CHARACTERS.charAt(index));
            }

            String generatedPNR = pnr.toString();

            if (!this.existsByPnr(generatedPNR)) {
                return generatedPNR;
            }
        }

        throw new IllegalStateException(
                "Unable to generate a unique PNR. Please retry."
        );
    }

    public void saveBookingConfirmedRepo(BookingConfirmed bookingConfirmed) {
        String pnr = generatePNR();

        bookingConfirmed.setPnr(pnr);

        bookingConfirmedRepo.save(bookingConfirmed);
    }

    public void updateBookingConfirmed(List<BookingSSR> ssrs, BookingConfirmed bookingConfirmed) {

        bookingConfirmed.setBookingSsrs(ssrs);

        bookingConfirmedRepo.save(bookingConfirmed);
    }

    public BookingConfirmed getBookingByPaymentId(String paymentId) {

        return bookingConfirmedRepo.findByPaymentId(paymentId);
    }

    public BookingConfirmed getBookingByIdempotentKey(String idempotentKey) {

        return bookingConfirmedRepo.findByIdempotentKey(idempotentKey);
    }

    public BookingConfirmed getBookingByPnr(String pnr) {

        return bookingConfirmedRepo.findByPnr(pnr);
    }
}
