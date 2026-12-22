package com.AI_investigator.service;

import com.AI_investigator.dto.OutboxEventStatus;
import com.AI_investigator.model.OutboxEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxEventPublishService {

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Autowired
    private OutboxEventService outboxEventService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OutboxStatusService outboxStatusService;

    @Scheduled(fixedDelay = 2000)
    public void publishConfirmedBookingEvent() {

        List<OutboxEvent> events = outboxEventService.findTop50ByStatusOrderByCreatedAtAsc(
                OutboxEventStatus.PENDING
        );

        for (OutboxEvent event : events) {

            try {

                kafkaProducerService.Publish(
                        objectMapper.writeValueAsString(event),
                        "booking.confirmed",
                        event.getId().toString()
                );
            } catch (Exception e) {

                log.error(
                        "Failed to publish event: {}",
                        event.getId(),
                        e
                );

                outboxStatusService.incrementAttempts(event.getId());
            }
        }
    }
}
