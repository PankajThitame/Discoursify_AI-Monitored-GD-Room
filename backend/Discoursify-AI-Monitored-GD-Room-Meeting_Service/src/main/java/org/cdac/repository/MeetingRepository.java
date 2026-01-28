package org.cdac.repository;
import java.util.Optional;

import org.cdac.entity.Meeting;
import org.cdac.enums.MeetingPrivacy;
import org.cdac.enums.MeetingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {
    Optional<Meeting> findByMeetingCode(String code);
    
    Optional<Meeting> findFirstByPrivacyAndStatusOrderByCreatedAtAsc(
            MeetingPrivacy privacy,
            MeetingStatus status
        );
    
}