package org.example.badminton.repository;

import org.example.badminton.domain.Attendance;
import org.example.badminton.domain.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // ✅ 특정 이벤트의 전체 참석자
    List<Attendance> findByEvent_Id(Long eventId);

    // ✅ 특정 이벤트 + 특정 상태 (GOING, ATTENDED 등)
    List<Attendance> findByEvent_IdAndStatus(Long eventId, AttendanceStatus status);

    // ✅ 특정 유저의 모든 참석 기록
    List<Attendance> findByUser_Id(Long userId);

    // ✅ 특정 이벤트에서 특정 유저의 참석 정보 (중복 방지용)
    Optional<Attendance> findByEvent_IdAndUser_Id(Long eventId, Long userId);

    // ✅ 특정 이벤트에서 특정 상태 인원 수
    long countByEvent_IdAndStatus(Long eventId, AttendanceStatus status);

    // ✅ 특정 이벤트에 이미 신청했는지 확인
    boolean existsByEvent_IdAndUser_Id(Long eventId, Long userId);
}
