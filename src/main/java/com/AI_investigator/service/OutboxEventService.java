package com.AI_investigator.service;

import com.AI_investigator.Repo.OutboxEventRepo;
import com.AI_investigator.dto.OutboxEventStatus;
import com.AI_investigator.model.OutboxEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OutboxEventService {

    @Autowired
    private OutboxEventRepo outboxEventRepo;

    public OutboxEvent save(OutboxEvent event) {

        return outboxEventRepo.save(event);
    }

    public OutboxEvent findById(Long id) {

        return outboxEventRepo.findById(id).orElse(null);
    }

    public List<OutboxEvent> findTop50ByStatusOrderByCreatedAtAsc(OutboxEventStatus outboxEventStatus) {
        return outboxEventRepo.findTop50ByStatusOrderByCreatedAtAsc(
                outboxEventStatus
        );
    }
}
