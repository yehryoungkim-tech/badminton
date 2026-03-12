package org.example.badminton.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.badminton.domain.Attendance;
import org.example.badminton.domain.AttendanceStatus;
import org.example.badminton.dto.attendance.AttendanceCreateRequest;
import org.example.badminton.dto.attendance.AttendanceResponse;
import org.example.badminton.dto.attendance.UpdateStatusRequest;
import org.example.badminton.service.AttendanceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/attendances")
public class AttendanceController {

    private final AttendanceService attendanceService;

    private static AttendanceResponse toResponse(Attendance a) {
        Long eventId = (a.getEvent() != null) ? a.getEvent().getId() : null;
        Long userId = (a.getUser() != null) ? a.getUser().getId() : null;
        return new AttendanceResponse(
                a.getId(),
                eventId,
                userId,
                a.getStatus(),
                a.getCheckedInAt(),
                a.getNote()
        );
    }

    @PostMapping
    public ResponseEntity<AttendanceResponse> create(@Valid @RequestBody AttendanceCreateRequest req) {
        Attendance saved = attendanceService.createAttendance(
                req.eventId(),
                req.userId(),
                req.status(),
                req.note()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AttendanceResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(attendanceService.getAttendanceById(id)));
    }

    @GetMapping("/by-event/{eventId}")
    public ResponseEntity<List<AttendanceResponse>> byEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(
                attendanceService.getAttendancesByEvent(eventId)
                        .stream()
                        .map(AttendanceController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/by-event/{eventId}/by-status")
    public ResponseEntity<List<AttendanceResponse>> byEventAndStatus(
            @PathVariable Long eventId,
            @RequestParam AttendanceStatus status
    ) {
        return ResponseEntity.ok(
                attendanceService.getAttendancesByEventAndStatus(eventId, status)
                        .stream()
                        .map(AttendanceController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<AttendanceResponse>> byUser(@PathVariable Long userId) {
        return ResponseEntity.ok(
                attendanceService.getAttendancesByUser(userId)
                        .stream()
                        .map(AttendanceController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/by-event/{eventId}/by-user/{userId}")
    public ResponseEntity<AttendanceResponse> byEventAndUser(
            @PathVariable Long eventId,
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                toResponse(attendanceService.getAttendanceByEventAndUser(eventId, userId))
        );
    }

    @PatchMapping("/{attendanceId}/status")
    public ResponseEntity<AttendanceResponse> updateStatus(
            @PathVariable Long attendanceId,
            @Valid @RequestBody UpdateStatusRequest req
    ) {
        return ResponseEntity.ok(
                toResponse(attendanceService.updateStatus(attendanceId, req.status()))
        );
    }

    @PostMapping("/{attendanceId}/check-in")
    public ResponseEntity<AttendanceResponse> checkIn(@PathVariable Long attendanceId) {
        return ResponseEntity.ok(toResponse(attendanceService.checkIn(attendanceId)));
    }

    @GetMapping("/by-event/{eventId}/count")
    public ResponseEntity<Long> countByEventAndStatus(
            @PathVariable Long eventId,
            @RequestParam AttendanceStatus status
    ) {
        return ResponseEntity.ok(attendanceService.countByEventAndStatus(eventId, status));
    }

    @DeleteMapping("/{attendanceId}")
    public ResponseEntity<Void> delete(@PathVariable Long attendanceId) {
        attendanceService.deleteAttendance(attendanceId);
        return ResponseEntity.noContent().build();
    }
}