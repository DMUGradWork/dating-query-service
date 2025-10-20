package com.grewmeet.dating.datingqueryservice.domain;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Document(collection = "dating_events")
public class DatingEvent {
    @Id
    private String id; // MongoDB _id

    @Indexed(unique = true)
    private UUID meetingUuid; // 비즈니스 키 (Command Side의 meetingUuid)

    @TextIndexed
    private String title;

    @TextIndexed
    private String description;

    private UUID hostAuthUserId; // 호스트 사용자 ID

    private String hostNickname; // 호스트 닉네임

    @Indexed
    private LocalDateTime meetingDateTime;

    @TextIndexed
    private String location;

    private Integer maxMaleParticipants; // 남성 최대 정원

    private Integer maxFemaleParticipants; // 여성 최대 정원

    private Integer currentMaleParticipants; // 현재 남성 참여자 수

    private Integer currentFemaleParticipants; // 현재 여성 참여자 수

    @Indexed
    private EventStatus status;

    @Indexed
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}