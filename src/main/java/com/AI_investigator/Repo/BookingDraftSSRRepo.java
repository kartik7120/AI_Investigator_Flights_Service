package com.AI_investigator.Repo;

import com.AI_investigator.model.BookingDraftSSR;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingDraftSSRRepo extends JpaRepository<BookingDraftSSR, Long> {

    List<BookingDraftSSR> findByDraftFlight_Id(Long draftFlightId);
}
