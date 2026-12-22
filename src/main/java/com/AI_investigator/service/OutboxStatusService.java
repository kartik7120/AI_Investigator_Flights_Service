package com.AI_investigator.service;

import com.AI_investigator.dto.OutboxEventStatus;
import com.AI_investigator.model.OutboxEvent;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OutboxStatusService {

    @Autowired
    private OutboxEventService outboxEventService;

    @Transactional
    public void markAsPublished(Long id) {

        OutboxEvent event = outboxEventService.findById(id);

        if (event == null) {
            throw new RuntimeException("No event found");
        }

        event.setStatus(OutboxEventStatus.SUCCESS);
        event.setAttempts(event.getAttempts() + 1);
        event.setPublishedAt(LocalDateTime.now());
    }


    @Transactional
    public void incrementAttempts(Long id) {

        OutboxEvent event = outboxEventService
                .findById(id);

        event.setAttempts(event.getAttempts() + 1);
    }

}
