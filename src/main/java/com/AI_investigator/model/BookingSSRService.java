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
}
