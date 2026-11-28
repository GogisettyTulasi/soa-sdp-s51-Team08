package com.klef.sdp.service;

import java.time.LocalDate;
import java.util.List;
import com.klef.sdp.entity.Event;

import com.klef.sdp.dto.EventRequest;
import com.klef.sdp.dto.EventResponse;

public interface EventService {

    EventResponse saveEvent(EventRequest request);

    List<EventResponse> getAllEvents();

    EventResponse getEventById(Long id);

    EventResponse updateEvent(Long id, EventRequest request);

    void deleteEvent(Long id);

    EventResponse bookSeats(Long id, int seats);

    EventResponse releaseSeats(Long id, int seats);
    
    List<EventResponse> getEventsByLocation(String location);
    
    List<EventResponse> getEventsByDatePeriod(
            LocalDate startDate, LocalDate endDate);
    List<EventResponse> getUpcomingEvents();
    
    List<EventResponse> getEventsByCategory(Event.Category category);
}