package org.example.badminton.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.badminton.domain.Event;
import org.example.badminton.domain.EventType;
import org.example.badminton.dto.event.EventCreateRequest;
import org.example.badminton.dto.event.EventResponse;
import org.example.badminton.dto.event.EventUpdateRequest;
import org.example.badminton.service.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    private static EventResponse toResponse(Event e) {
        Long groupId = (e.getGroup() != null) ? e.getGroup().getId() : null;
        Long createdById = (e.getCreatedBy() != null) ? e.getCreatedBy().getId() : null;

        return new EventResponse(
                e.getId(),
                groupId,
                e.getTitle(),
                e.getEventType(),
                e.getLocation(),
                e.getStartTime(),
                e.getEndTime(),
                e.getCapacity(),
                e.getNotes(),
                createdById,
                e.getCreatedAt()
        );
    }

    @PostMapping
    public ResponseEntity<EventResponse> create(@Valid @RequestBody EventCreateRequest req) {
        Event e = Event.builder()
                .title(req.title())
                .eventType(req.eventType())
                .location(req.location())
                .startTime(req.startTime())
                .endTime(req.endTime())
                .capacity(req.capacity())
                .notes(req.notes())
                .build();

        Event saved = eventService.createEvent(e, req.groupId(), req.createdByUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(eventService.getEventById(id)));
    }

    @GetMapping("/by-group/{groupId}")
    public ResponseEntity<List<EventResponse>> getByGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(
                eventService.getEventsByGroupId(groupId)
                        .stream()
                        .map(EventController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/by-group/{groupId}/by-type")
    public ResponseEntity<List<EventResponse>> getByGroupAndType(
            @PathVariable Long groupId,
            @RequestParam EventType type
    ) {
        return ResponseEntity.ok(
                eventService.getEventsByGroupAndType(groupId, type)
                        .stream()
                        .map(EventController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<EventResponse>> searchByTitle(@RequestParam String keyword) {
        return ResponseEntity.ok(
                eventService.searchEventsByTitle(keyword)
                        .stream()
                        .map(EventController::toResponse)
                        .toList()
        );
    }

    @PutMapping("/{eventId}")
    public ResponseEntity<EventResponse> update(
            @PathVariable Long eventId,
            @RequestBody EventUpdateRequest req
    ) {
        Event updated = Event.builder()
                .title(req.title())
                .eventType(req.eventType())
                .location(req.location())
                .startTime(req.startTime())
                .endTime(req.endTime())
                .capacity(req.capacity())
                .notes(req.notes())
                .build();

        return ResponseEntity.ok(toResponse(eventService.updateEvent(eventId, updated)));
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<Void> delete(@PathVariable Long eventId) {
        eventService.deleteEvent(eventId);
        return ResponseEntity.noContent().build();
    }
}