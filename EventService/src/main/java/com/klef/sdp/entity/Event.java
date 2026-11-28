package com.klef.sdp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "events")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long eventId;

    private String eventName;

    private String location;

    private LocalDate eventDate;

    private int totalSeats;

    private int availableSeats;

    @Enumerated(EnumType.STRING)
    private Category category;

    @PrePersist
    public void setDate() {
        if (eventDate == null) {
            eventDate = LocalDate.now();
        }
    }

    public enum Category {
        SPORTS,
        MOVIES,
        CONCERTS,
        CONFERENCES,
        FESTIVALS,
        OTHERS
    }
}