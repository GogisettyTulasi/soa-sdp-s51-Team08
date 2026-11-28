package com.klef.sdp.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.klef.sdp.entity.Booking;
import com.klef.sdp.client.EventClient;
import com.klef.sdp.client.UserClient;
import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;
import com.klef.sdp.dto.EventResponse;
import com.klef.sdp.dto.UserResponse;
import com.klef.sdp.repo.BookingRepository;
import com.klef.sdp.exception.ResourceNotFoundException;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserClient userClient;

    @Autowired
    private EventClient eventClient;

    public ResponseEntity<?> saveBookingFallback(
            BookingRequest request, Throwable ex) {

        Throwable cause = ex;

        while (cause != null) {
            if (cause instanceof FeignException.NotFound) {
                throw new ResourceNotFoundException(
                    "User or Event not found"
                );
            }
            cause = cause.getCause();
        }

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Required service is currently unavailable. Please try again later.");
    }

    @Override
    @CircuitBreaker(
        name = "UserService",
        fallbackMethod = "saveBookingFallback"
    )
    public ResponseEntity<?> saveBooking(BookingRequest request) {

        UserResponse user = userClient.getuserById(request.getUserId());

        if (user == null) {
            throw new ResourceNotFoundException(
                "User not found with id: " + request.getUserId()
            );
        }

        EventResponse event;

        try {
            event = eventClient.getEventById(request.getEventId());
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException(
                "Event not found with id: " + request.getEventId()
            );
        }

        if (request.getSeatsBooked() <= 0) {
            return ResponseEntity.badRequest()
                    .body("Seats must be greater than zero");
        }

        if (request.getSeatsBooked() > event.getAvailableSeats()) {
            return ResponseEntity.badRequest()
                    .body("Insufficient available seats");
        }

        eventClient.bookSeats(
            request.getEventId(),
            request.getSeatsBooked()
        );

        Booking booking = new Booking();
        booking.setUserId(request.getUserId());
        booking.setEventId(request.getEventId());
        booking.setSeatsBooked(request.getSeatsBooked());
        booking.setBookingStatus("PENDING");
        booking.setHoldExpiryTime(
            LocalDateTime.now().plusMinutes(5)
        );

        Booking saved = bookingRepository.save(booking);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapToResponse(saved));
    }

    public ResponseEntity<?> confirmBooking(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Booking not found with id: " + id
                    ));

        if (!"PENDING".equals(booking.getBookingStatus())) {
            return ResponseEntity.badRequest()
                    .body("Booking is not in PENDING status");
        }

        if (LocalDateTime.now().isAfter(booking.getHoldExpiryTime())) {

            eventClient.releaseSeats(
                booking.getEventId(),
                booking.getSeatsBooked()
            );

            booking.setBookingStatus("EXPIRED");
            bookingRepository.save(booking);

            return ResponseEntity.badRequest()
                    .body("Booking has expired. Seats released.");
        }

        booking.setBookingStatus("CONFIRMED");
        booking.setHoldExpiryTime(null);

        Booking updated = bookingRepository.save(booking);

        return ResponseEntity.ok(mapToResponse(updated));
    }

    @Override
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public BookingResponse getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Booking not found with id: " + id
                    ));

        return mapToResponse(booking);
    }

    @Override
    public BookingResponse updateBooking(Long id, BookingRequest request) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Booking not found with id: " + id
                    ));

        EventResponse event = eventClient.getEventById(request.getEventId());

        booking.setUserId(request.getUserId());
        booking.setEventId(request.getEventId());
        booking.setSeatsBooked(request.getSeatsBooked());

        Booking updated = bookingRepository.save(booking);

        return mapToResponse(updated);
    }

    @Override
    public void deleteBooking(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Booking not found with id: " + id
                    ));

        if ("PENDING".equals(booking.getBookingStatus())
                || "CONFIRMED".equals(booking.getBookingStatus())) {

            eventClient.releaseSeats(
                booking.getEventId(),
                booking.getSeatsBooked()
            );
        }

        bookingRepository.delete(booking);
    }

    @Override
    public List<BookingResponse> getBookingsByUserId(Long userId) {
        return bookingRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ResponseEntity<?> cancelBooking(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Booking not found with id: " + id
                    ));

        if ("CANCELLED".equals(booking.getBookingStatus())
                || "EXPIRED".equals(booking.getBookingStatus())) {
            return ResponseEntity.badRequest()
                    .body("Booking is already cancelled or expired");
        }

        if ("PENDING".equals(booking.getBookingStatus())
                || "CONFIRMED".equals(booking.getBookingStatus())) {

            eventClient.releaseSeats(
                booking.getEventId(),
                booking.getSeatsBooked()
            );
        }

        booking.setBookingStatus("CANCELLED");
        booking.setHoldExpiryTime(null);

        Booking updated = bookingRepository.save(booking);

        return ResponseEntity.ok(mapToResponse(updated));
    }

    private BookingResponse mapToResponse(Booking booking) {

        BookingResponse response = new BookingResponse();

        response.setBookingId(booking.getBookingId());
        response.setUserId(booking.getUserId());
        response.setEventId(booking.getEventId());
        response.setSeatsBooked(booking.getSeatsBooked());
        response.setBookingStatus(booking.getBookingStatus());

        return response;
    }
}
