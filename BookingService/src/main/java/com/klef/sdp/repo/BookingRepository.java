package com.klef.sdp.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klef.sdp.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long>
{
    List<Booking> findByUserId(Long userId);
    
    List<Booking> findByBookingStatusAndHoldExpiryTimeBefore(
    	    String status,
    	    LocalDateTime time
    	);
}