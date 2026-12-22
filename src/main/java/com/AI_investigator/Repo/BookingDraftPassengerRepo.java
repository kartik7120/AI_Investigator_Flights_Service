package com.AI_investigator.Repo;

import com.AI_investigator.model.BookingDraftPassenger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingDraftPassengerRepo extends JpaRepository<BookingDraftPassenger, Long> {

    BookingDraftPassenger findByDraftFlight_Id(long id);
}
