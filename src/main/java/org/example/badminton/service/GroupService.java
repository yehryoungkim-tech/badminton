package org.example.badminton.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.badminton.domain.Group;
import org.example.badminton.domain.User;
import org.example.badminton.repository.GroupRepository;
import org.example.badminton.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class GroupService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    // 그룹 생성
    public Group createGroup(Group group, Long createdByUserId) {
        User creator = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found. id=" + createdByUserId));

        if (group.getJoinCode() == null || group.getJoinCode().isBlank()) {
            group.setJoinCode(generateUniqueJoinCode());
        } else {
            // joinCode 중복 체크 (unique 컬럼이라 DB에서도 막히지만, 서비스에서 먼저 체크)
            if (groupRepository.findByJoinCode(group.getJoinCode()).isPresent()) {
                throw new IllegalArgumentException("JoinCode already exists: " + group.getJoinCode());
            }
        }

        group.setCreatedBy(creator);

        if (group.getCreatedAt() == null) {
            group.setCreatedAt(Instant.now());
        }

        return groupRepository.save(group);
    }

    @Transactional(readOnly = true)
    public List<Group> getAllGroups() {
        return groupRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Group getGroupById(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Group not found. id=" + id));
    }

    @Transactional(readOnly = true)
    public Group getGroupByJoinCode(String joinCode) {
        return groupRepository.findByJoinCode(joinCode)
                .orElseThrow(() -> new IllegalArgumentException("Group not found. joinCode=" + joinCode));
    }

    @Transactional(readOnly = true)
    public List<Group> getGroupsCreatedByUserId(Long userId) {
        return groupRepository.findByCreatedBy_Id(userId);
    }

    @Transactional(readOnly = true)
    public List<Group> searchGroupsByName(String keyword) {
        return groupRepository.findByNameContaining(keyword);
    }

    @Transactional(readOnly = true)
    public List<Group> getGroupsCreatedAfter(Instant time) {
        return groupRepository.findByCreatedAtAfter(time);
    }

    public Group updateGroup(Long groupId, Group updated) {
        Group group = getGroupById(groupId);

        if (updated.getName() != null) group.setName(updated.getName());
        if (updated.getDescription() != null) group.setDescription(updated.getDescription());

        // joinCode 변경을 허용하려면 중복 체크 필요
        if (updated.getJoinCode() != null && !updated.getJoinCode().isBlank()
                && !updated.getJoinCode().equals(group.getJoinCode())) {
            if (groupRepository.findByJoinCode(updated.getJoinCode()).isPresent()) {
                throw new IllegalArgumentException("JoinCode already exists: " + updated.getJoinCode());
            }
            group.setJoinCode(updated.getJoinCode());
        }

        return groupRepository.save(group);
    }

    public void deleteGroup(Long groupId) {
        Group group = getGroupById(groupId);
        groupRepository.delete(group);
    }

    private String generateUniqueJoinCode() {
        while (true) {
            String code = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            if (groupRepository.findByJoinCode(code).isEmpty()) {
                return code;
            }
        }
    }
}