package com.AI_investigator.model;

import com.AI_investigator.Repo.BookingSSRRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BookingSSRService {

    @Autowired
    private BookingSSRRepo bookingSSRRepo;

    public BookingSSR getBookingSSR(long ssrId) {

        return bookingSSRRepo.findById(ssrId).orElse(null);
    }

    public BookingSSR createSSR(SSR temp, BookingConfirmed bookingConfirmed) {

        BookingSSR t = new BookingSSR();

        t.setSsr(temp);
        t.setBooking(bookingConfirmed);
        t.setQuantity(1);
        t.setTotalPrice(temp.getPrice());

        return bookingSSRRepo.save(t);
    }
}
