package com.AI_investigator.Repo;

import com.AI_investigator.model.BookingSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingSeatRepo extends JpaRepository<BookingSeat, Long> {


}
