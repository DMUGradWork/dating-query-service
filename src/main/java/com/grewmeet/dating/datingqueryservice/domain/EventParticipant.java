package com.grewmeet.dating.datingqueryservice.domain;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Document(collection = "event_participants")
@CompoundIndex(name = "meeting_user_idx", def = "{'meetingUuid': 1, 'authUserId': 1}", unique = true)
public class EventParticipant {
    @Id
    private String id; // MongoDB _id

    @Indexed
    private UUID meetingUuid; // 미팅 UUID

    @Indexed
    private UUID authUserId; // 사용자 UUID

    private String gender; // 성별 (MALE/FEMALE) - 정원 계산용

    @Indexed
    private ParticipantStatus status;

    @Indexed
    private LocalDateTime joinedAt;

    private LocalDateTime leftAt; // 탈퇴 시각
}