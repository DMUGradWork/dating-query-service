package com.grewmeet.dating.datingqueryservice.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record DatingEventResponse(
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
    String status, // ACTIVE, FULL, CANCELLED
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}