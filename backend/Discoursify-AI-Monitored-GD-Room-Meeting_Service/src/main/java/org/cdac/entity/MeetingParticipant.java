package org.cdac.entity;

import java.time.Instant;

import org.cdac.enums.ParticipantRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "meeting_participants")
@Getter
@Setter
public class MeetingParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long meetingId;
    private Long userId;

    private Instant joinedAt = Instant.now();
    private Instant leftAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParticipantRole role;
}
