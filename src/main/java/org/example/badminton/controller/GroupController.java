package org.example.badminton.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.badminton.domain.Group;
import org.example.badminton.dto.group.GroupCreateRequest;
import org.example.badminton.dto.group.GroupResponse;
import org.example.badminton.dto.group.GroupUpdateRequest;
import org.example.badminton.service.GroupService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    private static GroupResponse toResponse(Group g) {
        Long createdById = (g.getCreatedBy() != null) ? g.getCreatedBy().getId() : null;
        return new GroupResponse(
                g.getId(),
                g.getName(),
                g.getDescription(),
                g.getJoinCode(),
                createdById,
                g.getCreatedAt()
        );
    }

    @PostMapping
    public ResponseEntity<GroupResponse> create(@Valid @RequestBody GroupCreateRequest req) {
        Group g = Group.builder()
                .name(req.name())
                .description(req.description())
                .joinCode(req.joinCode())
                .build();

        Group saved = groupService.createGroup(g, req.createdByUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping
    public ResponseEntity<List<GroupResponse>> getAll() {
        return ResponseEntity.ok(
                groupService.getAllGroups()
                        .stream()
                        .map(GroupController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<GroupResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(groupService.getGroupById(id)));
    }

    @GetMapping("/by-join-code")
    public ResponseEntity<GroupResponse> getByJoinCode(@RequestParam String joinCode) {
        return ResponseEntity.ok(toResponse(groupService.getGroupByJoinCode(joinCode)));
    }

    @GetMapping("/created-by/{userId}")
    public ResponseEntity<List<GroupResponse>> getCreatedBy(@PathVariable Long userId) {
        return ResponseEntity.ok(
                groupService.getGroupsCreatedByUserId(userId)
                        .stream()
                        .map(GroupController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<GroupResponse>> searchByName(@RequestParam String keyword) {
        return ResponseEntity.ok(
                groupService.searchGroupsByName(keyword)
                        .stream()
                        .map(GroupController::toResponse)
                        .toList()
        );
    }

    @PutMapping("/{groupId}")
    public ResponseEntity<GroupResponse> update(
            @PathVariable Long groupId,
            @RequestBody GroupUpdateRequest req
    ) {
        Group updated = Group.builder()
                .name(req.name())
                .description(req.description())
                .joinCode(req.joinCode())
                .build();

        return ResponseEntity.ok(toResponse(groupService.updateGroup(groupId, updated)));
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<Void> delete(@PathVariable Long groupId) {
        groupService.deleteGroup(groupId);
        return ResponseEntity.noContent().build();
    }
}