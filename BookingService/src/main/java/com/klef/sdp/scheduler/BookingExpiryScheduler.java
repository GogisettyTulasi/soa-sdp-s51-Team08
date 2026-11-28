
package com.klef.sdp.scheduler;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.klef.sdp.client.EventClient;
import com.klef.sdp.entity.Booking;
import com.klef.sdp.repo.BookingRepository;

@Component
public class BookingExpiryScheduler {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private EventClient eventClient;

    @Scheduled(fixedRate = 60000)
    public void expireBookings() {

        List<Booking> bookings =
            bookingRepository.findByBookingStatusAndHoldExpiryTimeBefore(
                "PENDING",
                LocalDateTime.now()
            );

        for (Booking booking : bookings) {
            try {
                eventClient.releaseSeats(
                    booking.getEventId(),
                    booking.getSeatsBooked()
                );

                booking.setBookingStatus("EXPIRED");
                booking.setHoldExpiryTime(null);

                bookingRepository.save(booking);

            } catch (Exception e) {
                System.out.println(
                    "Failed to expire booking: "
                    + booking.getBookingId()
                );
            }
        }
    }
}
