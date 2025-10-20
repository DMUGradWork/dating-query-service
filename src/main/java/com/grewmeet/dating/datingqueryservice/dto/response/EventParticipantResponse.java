package com.grewmeet.dating.datingqueryservice.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record EventParticipantResponse(
    UUID meetingUuid,
    UUID authUserId,
    String gender,
    String status, // ACTIVE, WITHDRAWN
    LocalDateTime joinedAt,
    LocalDateTime leftAt
) {}