package com.grewmeet.dating.datingqueryservice.repository;

import com.grewmeet.dating.datingqueryservice.domain.EventParticipant;
import com.grewmeet.dating.datingqueryservice.domain.ParticipantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventParticipantRepository extends MongoRepository<EventParticipant, String> {

    // 미팅과 사용자로 참여자 조회 (중복 참여 방지용)
    Optional<EventParticipant> findByMeetingUuidAndAuthUserId(UUID meetingUuid, UUID authUserId);

    // 특정 미팅의 특정 상태 참여자 조회
    List<EventParticipant> findByMeetingUuidAndStatus(UUID meetingUuid, ParticipantStatus status);

    Page<EventParticipant> findByMeetingUuidAndStatus(UUID meetingUuid, ParticipantStatus status, Pageable pageable);

    // 특정 사용자의 특정 상태 참여 이벤트 조회
    List<EventParticipant> findByAuthUserIdAndStatus(UUID authUserId, ParticipantStatus status);

    Page<EventParticipant> findByAuthUserIdAndStatus(UUID authUserId, ParticipantStatus status, Pageable pageable);

    // 특정 미팅의 활성 참여자 수 (전체)
    long countByMeetingUuidAndStatus(UUID meetingUuid, ParticipantStatus status);

    // 특정 미팅의 성별별 활성 참여자 수
    long countByMeetingUuidAndStatusAndGender(UUID meetingUuid, ParticipantStatus status, String gender);

    // 특정 미팅의 모든 참여자 삭제
    void deleteAllByMeetingUuid(UUID meetingUuid);
}