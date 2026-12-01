package edu.university.clubs.dto;

import edu.university.clubs.entity.Event;

import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        Long clubId,
        String clubName,
        String title,
        String description,
        String location,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        Integer capacity
) {
    public static EventResponse from(Event e) {
        return new EventResponse(e.getId(), e.getClub().getId(), e.getClub().getName(),
                e.getTitle(), e.getDescription(), e.getLocation(),
                e.getStartsAt(), e.getEndsAt(), e.getCapacity());
    }
}
