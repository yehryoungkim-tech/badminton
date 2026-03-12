package org.example.badminton.repository;

import org.example.badminton.domain.Membership;
import org.example.badminton.domain.MembershipRole;
import org.example.badminton.domain.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    // ✅ 특정 그룹의 모든 멤버
    List<Membership> findByGroup_Id(Long groupId);

    // ✅ 특정 유저가 속한 모든 그룹
    List<Membership> findByUser_Id(Long userId);

    // ✅ 특정 그룹 + 특정 상태 (ACTIVE/PENDING)
    List<Membership> findByGroup_IdAndStatus(Long groupId, MembershipStatus status);

    // ✅ 특정 그룹 + 특정 역할 (ADMIN/OFFICER/MEMBER)
    List<Membership> findByGroup_IdAndRole(Long groupId, MembershipRole role);

    // ✅ 특정 그룹에서 특정 유저 멤버십 조회 (중복 가입 방지용)
    Optional<Membership> findByGroup_IdAndUser_Id(Long groupId, Long userId);

    // ✅ 특정 유저가 특정 그룹에서 ACTIVE 상태인지 확인
    boolean existsByGroup_IdAndUser_IdAndStatus(
            Long groupId,
            Long userId,
            MembershipStatus status
    );
}
