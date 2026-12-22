package com.AI_investigator.service;

import com.AI_investigator.Repo.BookingSeatRepo;
import com.AI_investigator.Repo.SeatRepo;
import com.AI_investigator.dto.enums.SeatStatus;
import com.AI_investigator.model.BookingConfirmed;
import com.AI_investigator.model.BookingSeat;
import com.AI_investigator.model.Seat;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookingSeatService {

    @Autowired
    private BookingSeatRepo bookingSeatRepo;

    @Autowired
    private static SeatRepo seatRepo;

    @Transactional
    public static void updateSeatStatus(List<BookingSeat> bookingSeats) throws Exception {

        for (BookingSeat bookingSeat : bookingSeats) {

            Seat seat = seatRepo.findById(bookingSeat.getId()).orElse(null);

            if (seat == null) {
                throw new Exception("seat cannot be found");
            }

            seat.setStatus(SeatStatus.OCCUPIED);

            seatRepo.save(seat);
        }
    }

    public BookingSeat getSeats(long seatID) {

        return bookingSeatRepo.findById(seatID).orElse(null);
    }

    public BookingSeat createSeat(Seat temp, BookingConfirmed bookingConfirmed) {

        BookingSeat s = new BookingSeat();

        s.setBooking(bookingConfirmed);
        s.setSeat(temp);
        s.setSeatPrice(s.getSeatPrice());

        bookingSeatRepo.save(s);

        return s;
    }
}
