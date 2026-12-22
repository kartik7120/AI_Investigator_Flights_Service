package com.AI_investigator.Repo;

import com.AI_investigator.dto.OutboxEventStatus;
import com.AI_investigator.model.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutboxEventRepo extends JpaRepository<OutboxEvent, Long> {

    List<OutboxEvent> findTop50ByStatusOrderByCreatedAtAsc(
            OutboxEventStatus status
    );
}
