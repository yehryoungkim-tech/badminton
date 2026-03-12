package org.example.badminton.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.badminton.domain.*;
import org.example.badminton.repository.AttendanceRepository;
import org.example.badminton.repository.EventRepository;
import org.example.badminton.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    // 참석 신청 (중복 방지)
    public Attendance createAttendance(Long eventId, Long userId, AttendanceStatus status, String note) {
        if (attendanceRepository.existsByEvent_IdAndUser_Id(eventId, userId)) {
            throw new IllegalArgumentException("Attendance already exists. eventId=" + eventId + ", userId=" + userId);
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found. id=" + eventId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found. id=" + userId));

        Attendance attendance = Attendance.builder()
                .event(event)
                .user(user)
                .status(status != null ? status : AttendanceStatus.GOING)
                .note(note)
                .build();

        return attendanceRepository.save(attendance);
    }

    @Transactional(readOnly = true)
    public Attendance getAttendanceById(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Attendance not found. id=" + id));
    }

    @Transactional(readOnly = true)
    public Attendance getAttendanceByEventAndUser(Long eventId, Long userId) {
        return attendanceRepository.findByEvent_IdAndUser_Id(eventId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Attendance not found. eventId=" + eventId + ", userId=" + userId));
    }

    @Transactional(readOnly = true)
    public List<Attendance> getAttendancesByEvent(Long eventId) {
        return attendanceRepository.findByEvent_Id(eventId);
    }

    @Transactional(readOnly = true)
    public List<Attendance> getAttendancesByEventAndStatus(Long eventId, AttendanceStatus status) {
        return attendanceRepository.findByEvent_IdAndStatus(eventId, status);
    }

    @Transactional(readOnly = true)
    public List<Attendance> getAttendancesByUser(Long userId) {
        return attendanceRepository.findByUser_Id(userId);
    }

    public Attendance updateStatus(Long attendanceId, AttendanceStatus status) {
        Attendance attendance = getAttendanceById(attendanceId);
        attendance.setStatus(status);
        return attendanceRepository.save(attendance);
    }

    public Attendance checkIn(Long attendanceId) {
        Attendance attendance = getAttendanceById(attendanceId);
        attendance.setStatus(AttendanceStatus.ATTENDED);
        if (attendance.getCheckedInAt() == null) {
            attendance.setCheckedInAt(Instant.now());
        }
        return attendanceRepository.save(attendance);
    }

    @Transactional(readOnly = true)
    public long countByEventAndStatus(Long eventId, AttendanceStatus status) {
        return attendanceRepository.countByEvent_IdAndStatus(eventId, status);
    }

    public void deleteAttendance(Long attendanceId) {
        Attendance attendance = getAttendanceById(attendanceId);
        attendanceRepository.delete(attendance);
    }
}