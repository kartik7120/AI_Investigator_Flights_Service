package com.AI_investigator.service;

import com.AI_investigator.Repo.BookingSSRRepo;
import com.AI_investigator.Repo.SSRRepo;
import com.AI_investigator.model.BookingConfirmed;
import com.AI_investigator.model.BookingSSR;
import com.AI_investigator.model.SSR;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class SSRService {

    @Autowired
    private SSRRepo ssrRepo;

    @Autowired
    private BookingSSRRepo bookingSSRRepo;

    @Autowired
    private BookingConfirmedService bookingConfirmedService;

    public SSR getSSRList(int ssrID) {
        return ssrRepo.findById(Long.valueOf(ssrID)).orElse(null);
    }

    @Transactional
    public void adjustSSR(List<BookingSSR> ssrs, BookingConfirmed bookingConfirmed) throws Exception {

        for (int i = 0; i < ssrs.size(); i++) {

            SSR s = ssrRepo.findById(ssrs.get(i).getId()).orElse(null);

            assert s != null;

            if (s.getQuantity() - ssrs.get(i).getQuantity() < 1) {
                log.info("no inventory is left");
                throw new Exception("Inventory Exhausted");
            }

            s.setQuantity(s.getQuantity() - ssrs.get(i).getQuantity());

            ssrRepo.save(s);

            ssrs.get(i).setBooking(bookingConfirmed);

            bookingSSRRepo.save(ssrs.get(i));
        }

//        Update the status of the seat to blocked



        bookingConfirmedService.updateBookingConfirmed(ssrs, bookingConfirmed);
    }
}
