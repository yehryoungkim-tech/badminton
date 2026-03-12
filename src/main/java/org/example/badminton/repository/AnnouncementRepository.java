package org.example.badminton.repository;

import org.example.badminton.domain.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    // ✅ 특정 그룹의 전체 공지
    List<Announcement> findByGroup_Id(Long groupId);

    // ✅ 특정 그룹의 고정 공지 (pinned = true)
    List<Announcement> findByGroup_IdAndPinnedTrue(Long groupId);

    // ✅ 특정 그룹의 일반 공지 (pinned = false)
    List<Announcement> findByGroup_IdAndPinnedFalse(Long groupId);

    // ✅ 특정 유저가 작성한 공지
    List<Announcement> findByCreatedBy_Id(Long userId);

    // ✅ 특정 그룹의 최신순 정렬
    List<Announcement> findByGroup_IdOrderByCreatedAtDesc(Long groupId);

    // ✅ 제목 검색
    List<Announcement> findByGroup_IdAndTitleContaining(Long groupId, String keyword);
}
