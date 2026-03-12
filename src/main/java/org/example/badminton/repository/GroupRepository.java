package org.example.badminton.repository;

import org.example.badminton.domain.Group;
import org.example.badminton.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupRepository extends JpaRepository<Group, Long> {

    // joinCode 로 그룹 찾기
    Optional<Group> findByJoinCode(String joinCode);

    // 특정 유저가 만든 그룹 목록
    List<Group> findByCreatedBy(User createdBy);

    // createdBy의 id로 찾기 (더 많이 쓰임)
    List<Group> findByCreatedBy_Id(Long userId);

    // 이름으로 그룹 검색
    List<Group> findByNameContaining(String keyword);

    // 생성 시간 이후 그룹 조회
    List<Group> findByCreatedAtAfter(java.time.Instant time);
}
