package edu.university.clubs.service;

import edu.university.clubs.dto.EventRequest;
import edu.university.clubs.dto.EventResponse;
import edu.university.clubs.entity.Club;
import edu.university.clubs.entity.Event;
import edu.university.clubs.exception.BusinessRuleException;
import edu.university.clubs.exception.FieldValidationException;
import edu.university.clubs.exception.ResourceNotFoundException;
import edu.university.clubs.repository.ClubRepository;
import edu.university.clubs.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    private static final Duration MAX_DURATION = Duration.ofHours(24);
    private static final int DEFAULT_UPCOMING_DAYS = 30;

    private final EventRepository eventRepository;
    private final ClubRepository clubRepository;

    public EventService(EventRepository eventRepository, ClubRepository clubRepository) {
        this.eventRepository = eventRepository;
        this.clubRepository = clubRepository;
    }

    @Transactional
    public EventResponse create(Long clubId, EventRequest request) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResourceNotFoundException("Club", clubId));
        validateTimes(request);
        if (eventRepository.existsByClubIdAndTitleIgnoreCaseAndStartsAt(clubId, request.title().trim(), request.startsAt())) {
            throw new BusinessRuleException("Club '" + club.getName() + "' already has an event '"
                    + request.title().trim() + "' starting at " + request.startsAt());
        }
        Event event = new Event(club);
        apply(event, request);
        return EventResponse.from(eventRepository.save(event));
    }

    @Transactional(readOnly = true)
    public EventResponse findById(Long id) {
        return EventResponse.from(getEvent(id));
    }

    @Transactional
    public EventResponse update(Long id, EventRequest request) {
        Event event = getEvent(id);
        validateTimes(request);
        if (eventRepository.existsByClubIdAndTitleIgnoreCaseAndStartsAtAndIdNot(
                event.getClub().getId(), request.title().trim(), request.startsAt(), id)) {
            throw new BusinessRuleException("This club already has an event '"
                    + request.title().trim() + "' starting at " + request.startsAt());
        }
        apply(event, request);
        return EventResponse.from(event);
    }

    @Transactional
    public void delete(Long id) {
        eventRepository.delete(getEvent(id));
    }

    @Transactional(readOnly = true)
    public List<EventResponse> eventsOfClub(Long clubId) {
        if (!clubRepository.existsById(clubId)) {
            throw new ResourceNotFoundException("Club", clubId);
        }
        return eventRepository.findByClub(clubId).stream().map(EventResponse::from).toList();
    }

    /** Events of all clubs starting between "from" (default: now) and "to" (default: from + 30 days). */
    @Transactional(readOnly = true)
    public List<EventResponse> upcoming(LocalDateTime from, LocalDateTime to) {
        LocalDateTime start = from != null ? from : LocalDateTime.now();
        LocalDateTime end = to != null ? to : start.plusDays(DEFAULT_UPCOMING_DAYS);
        if (end.isBefore(start)) {
            throw new FieldValidationException("to", "'to' must not be before 'from'");
        }
        return eventRepository.findStartingBetween(start, end).stream().map(EventResponse::from).toList();
    }

    private void validateTimes(EventRequest request) {
        if (!request.endsAt().isAfter(request.startsAt())) {
            throw new FieldValidationException("endsAt", "endsAt must be after startsAt");
        }
        if (Duration.between(request.startsAt(), request.endsAt()).compareTo(MAX_DURATION) > 0) {
            throw new FieldValidationException("endsAt", "an event cannot last longer than 24 hours");
        }
    }

    private void apply(Event event, EventRequest request) {
        event.setTitle(request.title().trim());
        event.setDescription(request.description());
        event.setLocation(request.location().trim());
        event.setStartsAt(request.startsAt());
        event.setEndsAt(request.endsAt());
        event.setCapacity(request.capacity());
    }

    private Event getEvent(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
    }
}
