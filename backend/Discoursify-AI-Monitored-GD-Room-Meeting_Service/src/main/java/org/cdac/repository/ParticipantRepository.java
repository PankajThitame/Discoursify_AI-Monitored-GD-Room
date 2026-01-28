package org.cdac.repository;
import java.util.List;

import org.cdac.entity.MeetingParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipantRepository extends JpaRepository<MeetingParticipant, Long> {
    List<MeetingParticipant> findByMeetingId(Long meetingId);
    
    boolean existsByMeetingIdAndUserId(Long meetingId, Long userId);

}