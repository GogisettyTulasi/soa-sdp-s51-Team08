package com.klef.sdp.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.sdp.entity.Event;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByLocationContainingIgnoreCase(String location);
    
    List<Event> findByEventDateBetween(
    	    LocalDate startDate,
    	    LocalDate endDate
    	);
    
    List<Event> findByEventDateGreaterThanEqual(LocalDate date);
    
    List<Event> findByCategory(Event.Category category);
}