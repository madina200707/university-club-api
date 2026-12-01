package edu.university.clubs.controller;

import edu.university.clubs.dto.*;
import edu.university.clubs.entity.ClubCategory;
import edu.university.clubs.service.ClubService;
import edu.university.clubs.service.EventService;
import edu.university.clubs.service.MembershipService;
import edu.university.clubs.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/** HTTP layer only: reads the request, calls a service, chooses the status code. No business logic here. */
@RestController
@RequestMapping("/api/clubs")
public class ClubController {

    private final ClubService clubService;
    private final MembershipService membershipService;
    private final EventService eventService;
    private final ReportService reportService;

    public ClubController(ClubService clubService, MembershipService membershipService,
                          EventService eventService, ReportService reportService) {
        this.clubService = clubService;
        this.membershipService = membershipService;
        this.eventService = eventService;
        this.reportService = reportService;
    }

    @GetMapping
    public List<ClubResponse> getAll(@RequestParam(name = "category", required = false) ClubCategory category,
                                     @RequestParam(name = "name", required = false) String name) {
        return clubService.findAll(category, name);
    }

    @GetMapping("/{id}")
    public ClubResponse getById(@PathVariable("id") Long id) {
        return clubService.findById(id);
    }

    @PostMapping
    public ResponseEntity<ClubResponse> create(@Valid @RequestBody ClubRequest request) {
        ClubResponse created = clubService.create(request);
        return ResponseEntity.created(location("/api/clubs/{id}", created.id())).body(created);
    }

    @PutMapping("/{id}")
    public ClubResponse update(@PathVariable("id") Long id, @Valid @RequestBody ClubRequest request) {
        return clubService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        clubService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/members")
    public List<MembershipResponse> getMembers(@PathVariable("id") Long id) {
        return membershipService.activeMembersOfClub(id);
    }

    @GetMapping("/{id}/events")
    public List<EventResponse> getEvents(@PathVariable("id") Long id) {
        return eventService.eventsOfClub(id);
    }

    @PostMapping("/{id}/events")
    public ResponseEntity<EventResponse> createEvent(@PathVariable("id") Long id,
                                                     @Valid @RequestBody EventRequest request) {
        EventResponse created = eventService.create(id, request);
        return ResponseEntity.created(location("/api/events/{id}", created.id())).body(created);
    }

    @GetMapping("/{id}/stats")
    public ClubStatsResponse getStats(@PathVariable("id") Long id) {
        return reportService.clubStats(id);
    }

    private URI location(String path, Long id) {
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(path).buildAndExpand(id).toUri();
    }
}
