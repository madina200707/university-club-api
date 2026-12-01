package edu.university.clubs.controller;

import edu.university.clubs.dto.EventRequest;
import edu.university.clubs.dto.EventResponse;
import edu.university.clubs.service.EventService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/** Events are created through POST /api/clubs/{id}/events because an event always belongs to a club. */
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/upcoming")
    public List<EventResponse> getUpcoming(
            @RequestParam(name = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(name = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return eventService.upcoming(from, to);
    }

    @GetMapping("/{id}")
    public EventResponse getById(@PathVariable("id") Long id) {
        return eventService.findById(id);
    }

    @PutMapping("/{id}")
    public EventResponse update(@PathVariable("id") Long id, @Valid @RequestBody EventRequest request) {
        return eventService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        eventService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
