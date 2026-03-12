package org.example.badminton.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.badminton.domain.*;
import org.example.badminton.repository.GroupRepository;
import org.example.badminton.repository.MembershipRepository;
import org.example.badminton.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    // 그룹 가입 요청 (기본: PENDING)
    public Membership requestJoin(Long groupId, Long userId) {
        groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found. id=" + groupId));
        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found. id=" + userId));

        // 중복 가입 방지
        if (membershipRepository.findByGroup_IdAndUser_Id(groupId, userId).isPresent()) {
            throw new IllegalArgumentException("Membership already exists. groupId=" + groupId + ", userId=" + userId);
        }

        Group group = groupRepository.findById(groupId).get();
        User user = userRepository.findById(userId).get();

        Membership membership = Membership.builder()
                .group(group)
                .user(user)
                .role(MembershipRole.MEMBER)
                .status(MembershipStatus.PENDING)
                .build();

        return membershipRepository.save(membership);
    }

    // 가입 승인 (PENDING -> ACTIVE)
    public Membership approveMembership(Long membershipId) {
        Membership membership = getMembershipById(membershipId);

        membership.setStatus(MembershipStatus.ACTIVE);
        if (membership.getJoinedAt() == null) {
            membership.setJoinedAt(Instant.now());
        }

        return membershipRepository.save(membership);
    }

    // 역할 변경
    public Membership changeRole(Long membershipId, MembershipRole role) {
        Membership membership = getMembershipById(membershipId);
        membership.setRole(role);
        return membershipRepository.save(membership);
    }

    @Transactional(readOnly = true)
    public Membership getMembershipById(Long id) {
        return membershipRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Membership not found. id=" + id));
    }

    @Transactional(readOnly = true)
    public List<Membership> getMembershipsByGroupId(Long groupId) {
        return membershipRepository.findByGroup_Id(groupId);
    }

    @Transactional(readOnly = true)
    public List<Membership> getMembershipsByUserId(Long userId) {
        return membershipRepository.findByUser_Id(userId);
    }

    @Transactional(readOnly = true)
    public Membership getMembershipByGroupAndUser(Long groupId, Long userId) {
        return membershipRepository.findByGroup_IdAndUser_Id(groupId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Membership not found. groupId=" + groupId + ", userId=" + userId));
    }

    @Transactional(readOnly = true)
    public boolean isActiveMember(Long groupId, Long userId) {
        return membershipRepository.existsByGroup_IdAndUser_IdAndStatus(groupId, userId, MembershipStatus.ACTIVE);
    }

    // 그룹 탈퇴(삭제)
    public void leaveGroup(Long groupId, Long userId) {
        Membership membership = getMembershipByGroupAndUser(groupId, userId);
        membershipRepository.delete(membership);
    }

    public void deleteMembership(Long membershipId) {
        Membership membership = getMembershipById(membershipId);
        membershipRepository.delete(membership);
    }
}