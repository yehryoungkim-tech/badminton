package org.example.badminton.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.badminton.domain.Announcement;
import org.example.badminton.dto.announcement.AnnouncementCreateRequest;
import org.example.badminton.dto.announcement.AnnouncementResponse;
import org.example.badminton.dto.announcement.AnnouncementUpdateRequest;
import org.example.badminton.service.AnnouncementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    private static AnnouncementResponse toResponse(Announcement a) {
        Long groupId = (a.getGroup() != null) ? a.getGroup().getId() : null;
        Long createdById = (a.getCreatedBy() != null) ? a.getCreatedBy().getId() : null;

        return new AnnouncementResponse(
                a.getId(),
                groupId,
                a.getTitle(),
                a.getContent(),
                a.isPinned(),
                createdById,
                a.getCreatedAt()
        );
    }

    @PostMapping
    public ResponseEntity<AnnouncementResponse> create(@Valid @RequestBody AnnouncementCreateRequest req) {
        Announcement a = Announcement.builder()
                .title(req.title())
                .content(req.content())
                .pinned(req.pinned())
                .build();

        Announcement saved = announcementService.createAnnouncement(a, req.groupId(), req.createdByUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnnouncementResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(announcementService.getAnnouncementById(id)));
    }

    @GetMapping("/by-group/{groupId}")
    public ResponseEntity<List<AnnouncementResponse>> getByGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(
                announcementService.getAnnouncementsByGroup(groupId)
                        .stream()
                        .map(AnnouncementController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/by-group/{groupId}/latest")
    public ResponseEntity<List<AnnouncementResponse>> latest(@PathVariable Long groupId) {
        return ResponseEntity.ok(
                announcementService.getAnnouncementsLatest(groupId)
                        .stream()
                        .map(AnnouncementController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/by-group/{groupId}/pinned")
    public ResponseEntity<List<AnnouncementResponse>> pinned(@PathVariable Long groupId) {
        return ResponseEntity.ok(
                announcementService.getPinnedAnnouncements(groupId)
                        .stream()
                        .map(AnnouncementController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/by-group/{groupId}/normal")
    public ResponseEntity<List<AnnouncementResponse>> normal(@PathVariable Long groupId) {
        return ResponseEntity.ok(
                announcementService.getNormalAnnouncements(groupId)
                        .stream()
                        .map(AnnouncementController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/by-creator/{userId}")
    public ResponseEntity<List<AnnouncementResponse>> byCreator(@PathVariable Long userId) {
        return ResponseEntity.ok(
                announcementService.getAnnouncementsByCreator(userId)
                        .stream()
                        .map(AnnouncementController::toResponse)
                        .toList()
        );
    }

    @GetMapping("/by-group/{groupId}/search")
    public ResponseEntity<List<AnnouncementResponse>> search(
            @PathVariable Long groupId,
            @RequestParam String keyword
    ) {
        return ResponseEntity.ok(
                announcementService.searchByTitle(groupId, keyword)
                        .stream()
                        .map(AnnouncementController::toResponse)
                        .toList()
        );
    }

    @PutMapping("/{announcementId}")
    public ResponseEntity<AnnouncementResponse> update(
            @PathVariable Long announcementId,
            @RequestBody AnnouncementUpdateRequest req
    ) {
        Announcement updated = Announcement.builder()
                .title(req.title())
                .content(req.content())
                .pinned(req.pinned())
                .build();

        return ResponseEntity.ok(
                toResponse(announcementService.updateAnnouncement(announcementId, updated))
        );
    }

    @PatchMapping("/{announcementId}/pinned")
    public ResponseEntity<AnnouncementResponse> setPinned(
            @PathVariable Long announcementId,
            @RequestParam boolean pinned
    ) {
        return ResponseEntity.ok(toResponse(announcementService.setPinned(announcementId, pinned)));
    }

    @DeleteMapping("/{announcementId}")
    public ResponseEntity<Void> delete(@PathVariable Long announcementId) {
        announcementService.deleteAnnouncement(announcementId);
        return ResponseEntity.noContent().build();
    }
}