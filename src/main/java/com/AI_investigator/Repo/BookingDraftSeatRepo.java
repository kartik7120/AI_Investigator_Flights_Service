package com.AI_investigator.Repo;

import com.AI_investigator.model.BookingDraftSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingDraftSeatRepo extends JpaRepository<BookingDraftSeat, Integer> {

    List<BookingDraftSeat> findByDraftFlight_Id(Long draftFlightId);
}
