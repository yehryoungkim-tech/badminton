package org.example.badminton.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.badminton.domain.Announcement;
import org.example.badminton.domain.Group;
import org.example.badminton.domain.User;
import org.example.badminton.repository.AnnouncementRepository;
import org.example.badminton.repository.GroupRepository;
import org.example.badminton.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    public Announcement createAnnouncement(Announcement announcement, Long groupId, Long createdByUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found. id=" + groupId));
        User creator = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found. id=" + createdByUserId));

        if (announcement.getTitle() == null || announcement.getTitle().isBlank()) {
            throw new IllegalArgumentException("Announcement title is required.");
        }
        if (announcement.getContent() == null || announcement.getContent().isBlank()) {
            throw new IllegalArgumentException("Announcement content is required.");
        }

        announcement.setGroup(group);
        announcement.setCreatedBy(creator);

        if (announcement.getCreatedAt() == null) {
            announcement.setCreatedAt(Instant.now());
        }

        return announcementRepository.save(announcement);
    }

    @Transactional(readOnly = true)
    public Announcement getAnnouncementById(Long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Announcement not found. id=" + id));
    }

    @Transactional(readOnly = true)
    public List<Announcement> getAnnouncementsByGroup(Long groupId) {
        return announcementRepository.findByGroup_Id(groupId);
    }

    @Transactional(readOnly = true)
    public List<Announcement> getPinnedAnnouncements(Long groupId) {
        return announcementRepository.findByGroup_IdAndPinnedTrue(groupId);
    }

    @Transactional(readOnly = true)
    public List<Announcement> getNormalAnnouncements(Long groupId) {
        return announcementRepository.findByGroup_IdAndPinnedFalse(groupId);
    }

    @Transactional(readOnly = true)
    public List<Announcement> getAnnouncementsLatest(Long groupId) {
        return announcementRepository.findByGroup_IdOrderByCreatedAtDesc(groupId);
    }

    @Transactional(readOnly = true)
    public List<Announcement> getAnnouncementsByCreator(Long userId) {
        return announcementRepository.findByCreatedBy_Id(userId);
    }

    @Transactional(readOnly = true)
    public List<Announcement> searchByTitle(Long groupId, String keyword) {
        return announcementRepository.findByGroup_IdAndTitleContaining(groupId, keyword);
    }

    public Announcement updateAnnouncement(Long announcementId, Announcement updated) {
        Announcement announcement = getAnnouncementById(announcementId);

        if (updated.getTitle() != null) announcement.setTitle(updated.getTitle());
        if (updated.getContent() != null) announcement.setContent(updated.getContent());
        // pinned 변경 허용
        announcement.setPinned(updated.isPinned());

        return announcementRepository.save(announcement);
    }

    public Announcement setPinned(Long announcementId, boolean pinned) {
        Announcement announcement = getAnnouncementById(announcementId);
        announcement.setPinned(pinned);
        return announcementRepository.save(announcement);
    }

    public void deleteAnnouncement(Long announcementId) {
        Announcement announcement = getAnnouncementById(announcementId);
        announcementRepository.delete(announcement);
    }
}