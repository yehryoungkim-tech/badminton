package org.example.badminton.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.badminton.domain.Event;
import org.example.badminton.domain.EventType;
import org.example.badminton.domain.Group;
import org.example.badminton.domain.User;
import org.example.badminton.repository.EventRepository;
import org.example.badminton.repository.GroupRepository;
import org.example.badminton.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EventService {

    private final EventRepository eventRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    public Event createEvent(Event event, Long groupId, Long createdByUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found. id=" + groupId));
        User creator = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found. id=" + createdByUserId));

        if (event.getStartTime() == null || event.getEndTime() == null) {
            throw new IllegalArgumentException("Event startTime/endTime is required.");
        }
        if (!event.getStartTime().isBefore(event.getEndTime())) {
            throw new IllegalArgumentException("startTime must be before endTime.");
        }
        if (event.getCapacity() != null && event.getCapacity() < 0) {
            throw new IllegalArgumentException("capacity must be >= 0");
        }

        event.setGroup(group);
        event.setCreatedBy(creator);

        if (event.getCreatedAt() == null) {
            event.setCreatedAt(Instant.now());
        }

        return eventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found. id=" + id));
    }

    @Transactional(readOnly = true)
    public List<Event> getEventsByGroupId(Long groupId) {
        return eventRepository.findByGroup_Id(groupId);
    }

    @Transactional(readOnly = true)
    public List<Event> getEventsByGroupAndType(Long groupId, EventType type) {
        return eventRepository.findByGroup_IdAndEventType(groupId, type);
    }

    @Transactional(readOnly = true)
    public List<Event> getUpcomingEvents(Long groupId, Instant now) {
        return eventRepository.findByGroup_IdAndStartTimeAfter(groupId, now);
    }

    @Transactional(readOnly = true)
    public List<Event> getEventsBetween(Long groupId, Instant start, Instant end) {
        return eventRepository.findByGroup_IdAndStartTimeBetween(groupId, start, end);
    }

    @Transactional(readOnly = true)
    public List<Event> getEventsCreatedBy(Long userId) {
        return eventRepository.findByCreatedBy_Id(userId);
    }

    @Transactional(readOnly = true)
    public List<Event> searchEventsByTitle(String keyword) {
        return eventRepository.findByTitleContaining(keyword);
    }

    public Event updateEvent(Long eventId, Event updated) {
        Event event = getEventById(eventId);

        if (updated.getTitle() != null) event.setTitle(updated.getTitle());
        if (updated.getLocation() != null) event.setLocation(updated.getLocation());
        if (updated.getNotes() != null) event.setNotes(updated.getNotes());
        if (updated.getEventType() != null) event.setEventType(updated.getEventType());
        if (updated.getCapacity() != null) {
            if (updated.getCapacity() < 0) throw new IllegalArgumentException("capacity must be >= 0");
            event.setCapacity(updated.getCapacity());
        }

        // 시간 변경
        if (updated.getStartTime() != null) event.setStartTime(updated.getStartTime());
        if (updated.getEndTime() != null) event.setEndTime(updated.getEndTime());
        if (event.getStartTime() != null && event.getEndTime() != null
                && !event.getStartTime().isBefore(event.getEndTime())) {
            throw new IllegalArgumentException("startTime must be before endTime.");
        }

        return eventRepository.save(event);
    }

    public void deleteEvent(Long eventId) {
        Event event = getEventById(eventId);
        eventRepository.delete(event);
    }
}