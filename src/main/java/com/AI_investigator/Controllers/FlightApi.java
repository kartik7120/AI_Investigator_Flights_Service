package com.AI_investigator.Controllers;

import com.AI_investigator.Components.FlightMapper;
import com.AI_investigator.Components.SSRMapper;
import com.AI_investigator.Repo.BookingConfirmedRepo;
import com.AI_investigator.Repo.SSRRepo;
import com.AI_investigator.dto.*;
import com.AI_investigator.dto.enums.FareType;
import com.AI_investigator.model.*;
import com.AI_investigator.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin(origins = "*")
public class FlightApi {

    @Autowired
    private FlightService flightService;

    @Autowired
    private BookingDraftService bookingDraftService;

    @Autowired
    private FlightMapper flightMapper;

    @Autowired
    private SSRMapper ssrMapper;

    @Autowired
    private BookingDraftSSRService bookingDraftSSRService;

    @Autowired
    private BookingDraftSeatService bookingDraftSeatService;

    @Autowired
    private BookingDraftPassengerService bookingDraftPassengerService;

    @Autowired
    private SSRService ssrService;

    @Autowired
    private SeatService seatService;

    @Autowired
    private BookingConfirmedService bookingConfirmedService;

    @Autowired
    private BookingSSRService bookingSSRService;

    @Autowired
    private BookingSeatService bookingSeatsService;

    @PostMapping("/seedFlights")
    public ResponseEntity<List<Flight>> seedFlights() {

        List<Flight> flights = flightService.generateAndSeedFlights();
        return ResponseEntity.ok(flights);
    }

    @PostMapping("/getFlights")
    public ResponseEntity<List<GetFlightResponseDTO>> getFlights(@RequestBody GetFlightRequest getFlightRequest) {

        List<Flight> flights;

        flights = flightService.getFlights(getFlightRequest);

        List<GetFlightResponseDTO> flightsResponse = flightMapper.toDTO(flights);

        return ResponseEntity.ok(flightsResponse);
    }

    @GetMapping("/getSeatMap/{flightID}")
    public ResponseEntity<List<Seat>> getSeatMap(@PathVariable int flightID) {

        List<Seat> s = flightService.getSeatMap(flightID);

        System.out.println("SeatMap: " + s);

        return ResponseEntity.ok(s);
    }

    @PostMapping("/getFlightSSRs")
    public ResponseEntity<List<SSRDto>> getFlightSSRs(@RequestBody FlightSSRRequest flightSSRRequest) {

        List<SSR> ssrs;

        Long l = (long) flightSSRRequest.getFlightID();

        ssrs = flightService.getFlightSSR(flightSSRRequest.getFlightID(), FareType.valueOf(flightSSRRequest.getFareType()));

        List<SSRDto> ssrDtos = ssrMapper.getSSRDtos(ssrs);

        return ResponseEntity.ok(ssrDtos);
    }

    @GetMapping("/getFlight/{flightID}")
    public ResponseEntity<GetFlightResponseDTO> getFlightDetails(@PathVariable String flightID) {

        int fId = Integer.parseInt(flightID);

        Flight f = flightService.getFlight(fId);

        GetFlightResponseDTO getFlightResponseDTO = flightMapper.toDTO(f);

        return ResponseEntity.ok(getFlightResponseDTO);
    }

    @GetMapping("/hello")
    public String getHello() {
        return "Hellooooooooooooooooooooooooooooooo";
    }

    @PostMapping("/flight/{flightID}")
    public ResponseEntity<PaymentFlightDTO> getFlightPrice(@RequestParam("flightID") String flightID) {

        Flight flight = flightService.getFlight(flightID);

        Long id = flight.getId();
        String name = flight.getFlightNumber();
        BigDecimal price = flight.getCurrentPrice().getFirst().getBasePrice();

        return ResponseEntity.ok(new PaymentFlightDTO(id, name, price));

    }

    @PostMapping("/flight/{flightID}/ssr/{ssrID}")
    public ResponseEntity<PaymentSSRDTO> getSSR(@RequestParam("flightID") String flightID, @RequestParam("ssrID") String ssrID) {

        SSR ssr = ssrService.getSSRList(Integer.parseInt(flightID));

        return ResponseEntity.ok(new PaymentSSRDTO(ssr.getId(), ssr.getPrice(), ssr.getType().getFullName()));
    }

    @PostMapping("/flight/{flightID}/seat/{seatID}")
    public ResponseEntity<PaymentSeatDTO> getSeat(@RequestParam("flightID") String flightID, @RequestParam("seatID") String seatID) {

        Seat s = seatService.getSeatById(Integer.valueOf(seatID));

        String seatName = s.getSeatNumber();
        int price = s.getPrice();
        Long id = s.getId();

        return ResponseEntity.ok(new PaymentSeatDTO(id, price, seatName));
    }

    @PostMapping("/generateSessionID")
    public ResponseEntity<String> generateSessionID() {

        String sessionID = UUID.randomUUID().toString();

        BookingDraft bookingDraft = new BookingDraft();
        bookingDraft.setSessionId(sessionID);
        bookingDraft.setStatus(BookingDraftStatus.ACTIVE);
        bookingDraft.setExpiresAt(LocalDateTime.now().plusMinutes(30));
        bookingDraftService.saveBookingDraft(bookingDraft);
        return ResponseEntity.ok(sessionID);
    }

    @PostMapping("/bookingDraft/{sessionID}/flights/{idempotentKey}")
    public ResponseEntity<String> bookingDraft(
            @PathVariable String sessionID,
            @PathVariable String idempotentKey,
            @RequestBody List<BookingDraftFlightRequest> requests) {


        BookingDraft draft = bookingDraftService
                .getBookingDraftById(sessionID)
                .orElseThrow(() -> new RuntimeException("Booking draft not found"));

        bookingDraftService.createBookingDraft(requests, draft, idempotentKey);

        return ResponseEntity.ok("Flights added to booking draft");
    }

    @PostMapping("/bookingDraft/{sessionID}/passengers")
    public ResponseEntity<String> bookingDraftPassenger(
            @PathVariable String sessionID,
            @RequestBody List<BookingDraftPassengerRequest> requests
    ) {
        bookingDraftPassengerService.save(sessionID, requests);

        return ResponseEntity.ok("Passengers added to booking draft");
    }

    @PostMapping("/bookingDraft/{sessionID}/ssrs")
    public ResponseEntity<String> bookingDraftSSRs(
            @PathVariable String sessionID,
            @RequestBody List<BookingDraftSSRRequest> requests) {

        System.out.println("booking draft ssr requests : " + requests);

        if (requests.isEmpty()) {
            return ResponseEntity.ok("No SSRs added");
        }

        String resp = bookingDraftSSRService.createBookingDraftSSR(requests, sessionID);

        return ResponseEntity.ok("SSRs added to booking draft");
    }

    @PostMapping("/bookingDraft/{sessionID}/seats")
    public ResponseEntity<String> bookingDraftSeats(
            @PathVariable String sessionID,
            @RequestBody List<BookingDraftSeatDto> requests
    ) {
        String resp = bookingDraftSeatService.createBookingSSRService(requests, sessionID);

        return ResponseEntity.ok("Seats added to booking draft");
    }

    @GetMapping("/bookingStatus/{idempotentKey}")
    public ResponseEntity<BookingStatus> getBookingStatus(@PathVariable String idempotentKey) {

        BookingConfirmed confirmedBooking = bookingConfirmedService.getBookingByIdempotentKey(idempotentKey);

        return ResponseEntity.ok(confirmedBooking.getStatus());
    }

    @PostMapping("/booking/{pnr}")
    public ResponseEntity<BookingConfirmDTO> getBooking(@PathVariable String pnr) {

        BookingConfirmed confirmedBooking = bookingConfirmedService.getBookingByPnr(pnr);
        List<BookingSSR> bookingSSR = confirmedBooking.getBookingSsrs();
        List<BookingSeat> bookingSeats = confirmedBooking.getBookingSeats();

        BookingConfirmDTO dto = new BookingConfirmDTO(confirmedBooking, bookingSSR, bookingSeats);

        return ResponseEntity.ok(dto);
    }

    @PostMapping("/confirmBooking/{paymentID}")
    public ResponseEntity<String> confirmBooking(@RequestBody BookingConfirmedDTO bookingConfirmDTO, @PathVariable String paymentID) {

//        First need to take and decrease and add the bookingSSR model and BookingConfirmed Model with the payment ID

        List<BookingConfirmedDTO.BookingSSRDTO> ssrs = bookingConfirmDTO.bookingSsrs();

        try {

            BookingConfirmed bookingConfirmed = new BookingConfirmed();

            bookingConfirmed.setCurrency(bookingConfirmDTO.payment().currency());
            bookingConfirmed.setPaymentId(bookingConfirmDTO.payment().paymentId());
            bookingConfirmed.setTotalAmount(bookingConfirmDTO.payment().totalAmount());
            bookingConfirmed.setCustomerFirstName(bookingConfirmDTO.customer().firstName());
            bookingConfirmed.setCustomerLastName(bookingConfirmDTO.customer().lastName());
            bookingConfirmed.setCustomerPhone(bookingConfirmDTO.customer().phone());
            bookingConfirmed.setStatus(BookingStatus.valueOf(bookingConfirmDTO.status()));
            bookingConfirmed.setPnr(bookingConfirmDTO.pnr());

            List<BookingSSR> bookingSSRSFromDTO = new ArrayList<>();

            for (BookingConfirmedDTO.BookingSSRDTO bookingSSRDTO : bookingConfirmDTO.bookingSsrs()) {

                BookingSSR temp = bookingSSRService.getBookingSSR(bookingSSRDTO.id());

                bookingSSRSFromDTO.add(temp);
            }

            bookingConfirmed.setBookingSsrs(bookingSSRSFromDTO);
            Flight flight = flightService.getFlight(Math.toIntExact(bookingConfirmDTO.flight().flightId()));
            bookingConfirmed.setFlight(flight);

            List<BookingSeat> bookingSeats = new ArrayList<>();

            for (BookingSeatDTO seats : bookingConfirmDTO.seats()) {

                BookingSeat seat = bookingSeatsService.getSeats(seats.seatId()).orElse(null);

                bookingSeats.add(seat);
            }

            BookingSeatService.updateSeatStatus(bookingSeats);

            bookingConfirmed.setBookingSeats(bookingSeats);

            bookingConfirmedService.saveBookingConfirmedRepo(bookingConfirmed);

            List<BookingSSR> bookingSSRList = new ArrayList<>();

            for (BookingConfirmedDTO.BookingSSRDTO ssr : ssrs) {

                BookingSSR s = bookingSSRService.getBookingSSR(ssr.id());
                bookingSSRList.add(s);
            }

            ssrService.adjustSSR(bookingSSRList, bookingConfirmed);

        } catch (Exception e) {
//            TODO: Handle the exception here

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
        return ResponseEntity.ok("success");
    }
}