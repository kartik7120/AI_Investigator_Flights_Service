package com.AI_investigator.service;

import com.AI_investigator.Repo.OutboxEventRepo;
import com.AI_investigator.dto.*;
import com.AI_investigator.model.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class KafkaConsumerService {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookingDraftService bookingDraftService;

    @Autowired
    private BookingDraftSSRService bookingDraftSSRService;

    @Autowired
    private BookingDraftSeatService bookingDraftSeatService;

    @Autowired
    private RestClient restClient;

    @Qualifier("PaymentServiceInstance")
    private ServiceInstance serviceInstance;

    @Autowired
    private FlightService flightService;

    @Autowired
    private BookingSeatService bookingSeatService;

    @Autowired
    private BookingSSRService bookingSSRService;

    @Autowired
    private SSRService ssrService;

    @Autowired
    private BookingDraftPassengerService bookingDraftPassengerService;

    @Autowired
    private BookingConfirmedService bookingConfirmedService;

    @Autowired
    private OutboxEventRepo outboxEventRepo;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Autowired
    private PaymentsDTO getPayment(String idempotentKey) {

        URI url = serviceInstance.getUri();
        StringBuilder sb = new StringBuilder();

        try {
            String resp = restClient.get().uri(url + "/getPayment" + idempotentKey).retrieve().body(String.class);

            return objectMapper.readValue(
                    resp, PaymentsDTO.class
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private BigDecimal getTotalAmount(String idempotentKey) {

        return getPayment(idempotentKey).getAmount();
    }

    private void handleCommitFail(String paymentID, String idempotentKey) {

        BookingFailedDTO bookingFailedDTO = new BookingFailedDTO(paymentID, idempotentKey);

        kafkaProducerService.Publish(bookingFailedDTO.toString(), "booking.failed", idempotentKey);

    }

    @KafkaListener(
            topics = "booking.succeeded",
            groupId = "booking-service"
    )
    @Transactional
    public void processBookingConfirmed(
            String message,
            Acknowledgment acknowledgment
    ) {

        log.info("Booking success message received {}", message);
        BookingSuccessEvent bookingSuccessEvent = null;

        try {
            bookingSuccessEvent = objectMapper.readValue(message, BookingSuccessEvent.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        try {
            String idempotentKey = bookingSuccessEvent.idempotencyKey();

            BookingDraft bookingDraft = bookingDraftService.getBookingByIdempotentKey(idempotentKey).orElse(null);

            BookingConfirmed bookingConfirmed = new BookingConfirmed();
            bookingConfirmed.setIdempotentKey(idempotentKey);
            PaymentsDTO paymentsDTO = getPayment(idempotentKey);

            if (bookingDraft == null) {
//                Publish into the booking.failed since booking draft of the said booking does not exist
                log.info("Booking draft does not exists, idempotent key : " + idempotentKey);

                bookingConfirmed.setStatus(BookingStatus.FAILED);
                bookingConfirmed.setPaymentId(bookingSuccessEvent.paymentId());

                this.handleCommitFail(paymentsDTO.getPaymentId(), paymentsDTO.getIdempotencyKey());

            } else {
                List<BookingDraftFlight> flights = bookingDraft.getFlights();

                BookingDraftPassenger draftPassenger = bookingDraftPassengerService.getDraftPassengerByBookingDraftID(bookingDraft.getId());

                List<BookingDraftSeat> seats = new ArrayList<>();
                List<BookingDraftSSR> ssrs = new ArrayList<>();

                for (BookingDraftFlight flight : flights) {

                    List<BookingDraftSSR> ssr = bookingDraftSSRService.getDraftSSRByFlightID(flight.getId());

                    List<BookingDraftSeat> seat = bookingDraftSeatService.findSeatsByFlightID(flight.getId());

                    seats.addAll(seat);

                    ssrs.addAll(ssr);
                }

                Flight fl = flightService.getFlight(Math.toIntExact(flights.getFirst().getFlight().getId()));

                List<BookingSeat> st = new ArrayList<>();
                List<BookingSSR> sr = new ArrayList<>();

                for (BookingDraftSeat s : seats) {

//                    Create the seat and insert in the list

                    Seat temp = s.getSeat();

                    BookingSeat t = bookingSeatService.createSeat(temp, bookingConfirmed);

                    st.add(t);
                }

                for (BookingDraftSSR s : ssrs) {

                    SSR temp = s.getSsr();

                    BookingSSR t = bookingSSRService.createSSR(temp, bookingConfirmed);

                    sr.add(t);
                }

//            Convert the booking draft from draft to confirmed booking

                BookingSeatService.updateSeatStatus(st);

                ssrService.adjustSSR(sr, bookingConfirmed);

                bookingConfirmed.setFlight(fl);
                bookingConfirmed.setBookingSeats(st);
                bookingConfirmed.setBookingSsrs(sr);
                bookingConfirmed.setTotalAmount(paymentsDTO.getAmount());
                bookingConfirmed.setStatus(BookingStatus.CONFIRMED);
                bookingConfirmed.setCustomerFirstName(draftPassenger.getFirstName());
                bookingConfirmed.setCustomerLastName(draftPassenger.getLastName());
                bookingConfirmed.setCustomerPhone(draftPassenger.getPhoneNumber());
                bookingConfirmed.setPaymentId(bookingSuccessEvent.paymentId());
            }

            bookingConfirmedService.saveBookingConfirmedRepo(bookingConfirmed);

//            Also need to commit the normal models as well.

//            Now that everything is commited and published. push into the queue so that same is updated in the payment service as well

//            Need to implement the transactional outbox pattern

            OutboxEvent outboxEvent = new OutboxEvent();

            outboxEvent.setBookingConfirmed(bookingConfirmed);
            outboxEvent.setIdempotentKey(idempotentKey);

            outboxEventRepo.save(outboxEvent);

        } catch (Exception e) {
            if (bookingSuccessEvent != null) {

                log.info("booking success event : {}", bookingSuccessEvent);

                this.handleCommitFail(bookingSuccessEvent.paymentId(), bookingSuccessEvent.idempotencyKey());
            } else {
                log.error("no booking success was found {}", message);
            }
            log.error("error processing booking confirmed : {}", e.getMessage());
        }
    }
}
