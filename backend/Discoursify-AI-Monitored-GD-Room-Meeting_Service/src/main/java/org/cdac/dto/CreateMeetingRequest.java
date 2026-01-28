package org.cdac.dto;

import org.cdac.enums.MeetingPrivacy;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateMeetingRequest {

    private String title;
    private String topic;
    private String description;
    private Integer maxParticipants;
    private MeetingPrivacy privacy;

    // getters & setters
}
