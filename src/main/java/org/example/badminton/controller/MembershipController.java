package org.example.badminton.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.badminton.domain.Membership;
import org.example.badminton.dto.membership.ChangeRoleRequest;
import org.example.badminton.dto.membership.JoinRequest;
import org.example.badminton.dto.membership.MembershipResponse;
import org.example.badminton.service.MembershipService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/memberships")
public class MembershipController {

    private final MembershipService membershipService;

    private static MembershipResponse toResponse(Membership m) {
        Long groupId = (m.getGroup() != null) ? m.getGroup().getId() : null;
        Long userId = (m.getUser() != null) ? m.getUser().getId() : null;
        String status = (m.getStatus() != null) ? m.getStatus().name() : null;

        return new MembershipResponse(
                m.getId(),
                groupId,
                userId,
                m.getRole(),
                status,
                m.getJoinedAt()
        );
    }

    @PostMapping("/join-request")
    public ResponseEntity<MembershipResponse> requestJoin(@Valid @RequestBody JoinRequest req) {
        Membership saved = membershipService.requestJoin(req.groupId(), req.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PostMapping("/{membershipId}/approve")
    public ResponseEntity<MembershipResponse> approve(@PathVariable Long membershipId) {
        return ResponseEntity.ok(toResponse(membershipService.approveMembership(membershipId)));
    }

    @PatchMapping("/{membershipId}/role")
    public ResponseEntity<MembershipResponse> changeRole(
            @PathVariable Long membershipId,
            @Valid @RequestBody ChangeRoleRequest req
    ) {
        return ResponseEntity.ok(toResponse(membershipService.changeRole(membershipId, req.role())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MembershipResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(membershipService.getMembershipById(id)));
    }

    @GetMapping("/by-group/{groupId}")
    public ResponseEntity<List<MembershipResponse>> byGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(
                membershipService.getMembershipsByGroupId(groupId)
                        .stream()
                        .map(MembershipController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<MembershipResponse>> byUser(@PathVariable Long userId) {
        return ResponseEntity.ok(
                membershipService.getMembershipsByUserId(userId)
                        .stream()
                        .map(MembershipController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/by-group/{groupId}/by-user/{userId}")
    public ResponseEntity<MembershipResponse> byGroupAndUser(
            @PathVariable Long groupId,
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(toResponse(membershipService.getMembershipByGroupAndUser(groupId, userId)));
    }

    @DeleteMapping("/by-group/{groupId}/by-user/{userId}")
    public ResponseEntity<Void> leave(@PathVariable Long groupId, @PathVariable Long userId) {
        membershipService.leaveGroup(groupId, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{membershipId}")
    public ResponseEntity<Void> delete(@PathVariable Long membershipId) {
        membershipService.deleteMembership(membershipId);
        return ResponseEntity.noContent().build();
    }
}