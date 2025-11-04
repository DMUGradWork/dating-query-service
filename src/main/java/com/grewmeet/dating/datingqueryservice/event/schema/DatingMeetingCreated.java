package com.grewmeet.dating.datingqueryservice.event.schema;

import java.time.LocalDateTime;
import java.util.UUID;

public record DatingMeetingCreated(
        UUID meetingUuid,
        String title,
        String description,
        UUID hostAuthUserId,
        String hostNickname,
        LocalDateTime meetingDateTime,
        String location,
        Integer maxMaleParticipants,
        Integer maxFemaleParticipants,
        Integer currentMaleParticipants,
        Integer currentFemaleParticipants,
        LocalDateTime createdAt
) {}