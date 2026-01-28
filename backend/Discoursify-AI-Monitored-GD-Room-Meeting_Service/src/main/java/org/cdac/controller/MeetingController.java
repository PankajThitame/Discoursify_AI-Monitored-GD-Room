package org.cdac.controller;

import java.util.UUID;

import org.cdac.dto.CreateMeetingRequest;
import org.cdac.entity.Meeting;
import org.cdac.entity.MeetingParticipant;
import org.cdac.enums.MeetingPrivacy;
import org.cdac.enums.MeetingStatus;
import org.cdac.enums.ParticipantRole;
import org.cdac.repository.MeetingRepository;
import org.cdac.repository.ParticipantRepository;
import org.cdac.utility.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/meetings")
public class MeetingController {

    private final MeetingRepository meetingRepo;
    private final ParticipantRepository participantRepo;
    private final JwtUtil jwtUtil;

    public MeetingController(
            MeetingRepository meetingRepo,
            ParticipantRepository participantRepo,
            JwtUtil jwtUtil
    ) {
        this.meetingRepo = meetingRepo;
        this.participantRepo = participantRepo;
        this.jwtUtil = jwtUtil;
    }
    
    @GetMapping("/public/active")
    public ResponseEntity<Meeting> getActivePublicMeeting() {
        return meetingRepo
            .findFirstByPrivacyAndStatusOrderByCreatedAtAsc(
                MeetingPrivacy.PUBLIC, MeetingStatus.CREATED
            )
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.noContent().build());
    }


    // ---------------- CREATE MEETING ----------------
    @PostMapping
    public ResponseEntity<?> createMeeting(
            @RequestBody CreateMeetingRequest req,
            HttpServletRequest request
    ) {
        Long userId = jwtUtil.extractUserId(request);

        Meeting meeting = new Meeting();
        meeting.setMeetingCode(generateMeetingCode());
        meeting.setTitle(req.getTitle());
        meeting.setTopic(req.getTopic());
        meeting.setDescription(req.getDescription());
        meeting.setHostUserId(userId);
        meeting.setMaxParticipants(req.getMaxParticipants());
        meeting.setPrivacy(
                req.getPrivacy() != null ? req.getPrivacy() : MeetingPrivacy.PUBLIC
        );
        meeting.setStatus(MeetingStatus.CREATED);

        meetingRepo.save(meeting);

        // Auto-add host as participant
        MeetingParticipant host = new MeetingParticipant();
        host.setMeetingId(meeting.getId());
        host.setUserId(userId);
        host.setRole(ParticipantRole.HOST);
        participantRepo.save(host);

        return ResponseEntity.ok(meeting);
    }

    // ---------------- JOIN MEETING ----------------
    @PostMapping("/{code}/join")
    public ResponseEntity<?> joinMeeting(
            @PathVariable String code,
            HttpServletRequest request
    ) {
        Long userId = jwtUtil.extractUserId(request);

        Meeting meeting = meetingRepo.findByMeetingCode(code)
                .orElseThrow(() -> new RuntimeException("Meeting not found"));

        // Prevent duplicate joins
        boolean alreadyJoined = participantRepo
                .existsByMeetingIdAndUserId(meeting.getId(), userId);

        if (alreadyJoined) {
            return ResponseEntity.ok("Already joined");
        }

        MeetingParticipant participant = new MeetingParticipant();
        participant.setMeetingId(meeting.getId());
        participant.setUserId(userId);
        participant.setRole(ParticipantRole.PARTICIPANT);

        participantRepo.save(participant);

        return ResponseEntity.ok(meeting);
    }

    // ---------------- GET MEETING ----------------
    @GetMapping("/{code}")
    public ResponseEntity<?> getMeeting(@PathVariable String code) {
        Meeting meeting = meetingRepo.findByMeetingCode(code)
                .orElseThrow(() -> new RuntimeException("Meeting not found"));

        return ResponseEntity.ok(meeting);
    }

    // ---------------- UTILITY ----------------
    private String generateMeetingCode() {
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase();
    }
}
