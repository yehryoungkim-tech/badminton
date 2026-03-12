package org.example.badminton.repository;

import org.example.badminton.domain.Event;
import org.example.badminton.domain.EventType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    // ✅ 특정 그룹의 이벤트 전체 (Group 객체로)
    List<Event> findByGroup(org.example.badminton.domain.Group group);

    // ✅ 특정 그룹의 이벤트 전체 (group의 id로)  ⭐ 가장 자주 씀
    List<Event> findByGroup_Id(Long groupId);

    // ✅ 특정 그룹 + 이벤트 타입
    List<Event> findByGroup_IdAndEventType(Long groupId, EventType eventType);

    // ✅ 특정 그룹의 "시작 시간 이후" 이벤트들 (앞으로 예정된 이벤트)
    List<Event> findByGroup_IdAndStartTimeAfter(Long groupId, Instant time);

    // ✅ 특정 그룹의 기간 범위 이벤트들
    List<Event> findByGroup_IdAndStartTimeBetween(Long groupId, Instant start, Instant end);

    // ✅ 만든 사람 기준
    List<Event> findByCreatedBy_Id(Long userId);

    // ✅ 제목 검색 (부분 포함)
    List<Event> findByTitleContaining(String keyword);
}
