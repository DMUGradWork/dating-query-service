package com.grewmeet.dating.datingqueryservice.event.schema;

import java.time.LocalDateTime;
import java.util.UUID;

public record DatingMeetingDeleted(
        UUID meetingUuid,
        LocalDateTime deletedAt
) {}