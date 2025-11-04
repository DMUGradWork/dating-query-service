package com.grewmeet.dating.datingqueryservice.event;

import com.grewmeet.dating.datingqueryservice.domain.DatingEvent;
import com.grewmeet.dating.datingqueryservice.domain.EventParticipant;
import com.grewmeet.dating.datingqueryservice.domain.EventStatus;
import com.grewmeet.dating.datingqueryservice.domain.ParticipantStatus;
import com.grewmeet.dating.datingqueryservice.event.schema.*;
import com.grewmeet.dating.datingqueryservice.repository.DatingEventRepository;
import com.grewmeet.dating.datingqueryservice.repository.EventParticipantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 데이팅 이벤트 처리 구현체
 * DatingEventHandler 인터페이스를 구현하여 Kafka에서 수신한 이벤트를 처리하고
 * Read Model을 업데이트합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DatingEventHandlerImpl implements DatingEventHandler {
    
    private final DatingEventRepository datingEventRepository;
    private final EventParticipantRepository eventParticipantRepository;
    
    @Override
    public void handleMeetingCreated(DatingMeetingCreated event) {
        log.info("Processing DatingMeetingCreated event: {}", event);

        try {
            // 중복 이벤트 처리 방지 - 이미 존재하는지 확인
            if (datingEventRepository.findByMeetingUuid(event.meetingUuid()).isPresent()) {
                log.warn("Dating event already exists with UUID: {}", event.meetingUuid());
                return;
            }

            // DatingEvent 엔티티 생성
            DatingEvent datingEvent = DatingEvent.builder()
                    .meetingUuid(event.meetingUuid())
                    .title(event.title())
                    .description(event.description())
                    .hostAuthUserId(event.hostAuthUserId())
                    .hostNickname(event.hostNickname())
                    .meetingDateTime(event.meetingDateTime())
                    .location(event.location())
                    .maxMaleParticipants(event.maxMaleParticipants())
                    .maxFemaleParticipants(event.maxFemaleParticipants())
                    .currentMaleParticipants(event.currentMaleParticipants())
                    .currentFemaleParticipants(event.currentFemaleParticipants())
                    .status(EventStatus.ACTIVE) // 초기 상태는 ACTIVE
                    .createdAt(event.createdAt())
                    .updatedAt(event.createdAt())
                    .build();

            // 데이터베이스에 저장
            DatingEvent savedEvent = datingEventRepository.save(datingEvent);
            log.info("Successfully created dating event: {}", savedEvent.getMeetingUuid());

        } catch (Exception e) {
            log.error("Failed to process DatingMeetingCreated event: {}", event, e);
            throw new RuntimeException("Failed to create dating event", e);
        }
    }
    
    @Override
    public void handleMeetingUpdated(DatingMeetingUpdated event) {
        log.info("Processing DatingMeetingUpdated event: {}", event);

        try {
            // 1. 기존 DatingEvent 조회
            DatingEvent datingEvent = datingEventRepository.findByMeetingUuid(event.meetingUuid())
                    .orElseThrow(() -> new IllegalStateException(
                        "DatingEvent not found for meetingUuid: " + event.meetingUuid()));

            // 2. 필드 업데이트
            datingEvent.setTitle(event.title());
            datingEvent.setDescription(event.description());
            datingEvent.setMeetingDateTime(event.meetingDateTime());
            datingEvent.setLocation(event.location());
            datingEvent.setMaxMaleParticipants(event.maxMaleParticipants());
            datingEvent.setMaxFemaleParticipants(event.maxFemaleParticipants());
            datingEvent.setCurrentMaleParticipants(event.currentMaleParticipants());
            datingEvent.setCurrentFemaleParticipants(event.currentFemaleParticipants());
            datingEvent.setUpdatedAt(event.updatedAt());

            // 정원 변경으로 인한 상태 업데이트
            boolean isMaleFull = event.currentMaleParticipants() >= event.maxMaleParticipants();
            boolean isFemaleFull = event.currentFemaleParticipants() >= event.maxFemaleParticipants();

            if (isMaleFull && isFemaleFull) {
                datingEvent.setStatus(EventStatus.FULL);
            } else if (datingEvent.getStatus() == EventStatus.FULL) {
                datingEvent.setStatus(EventStatus.ACTIVE);
            }

            // 3. 데이터베이스 저장
            datingEventRepository.save(datingEvent);

            log.info("Successfully processed DatingMeetingUpdated event: meetingUuid={}, title={}, status={}",
                event.meetingUuid(), event.title(), datingEvent.getStatus());

        } catch (Exception e) {
            log.error("Failed to process DatingMeetingUpdated event: {}", event, e);
            throw new RuntimeException("Failed to update dating event", e);
        }
    }
    
    @Override
    public void handleMeetingDeleted(DatingMeetingDeleted event) {
        log.info("Processing DatingMeetingDeleted event: {}", event);

        try {
            // 1. DatingEvent 조회 및 상태를 CANCELLED로 변경
            DatingEvent datingEvent = datingEventRepository.findByMeetingUuid(event.meetingUuid())
                    .orElseThrow(() -> new IllegalStateException(
                        "DatingEvent not found for meetingUuid: " + event.meetingUuid()));

            datingEvent.setStatus(EventStatus.CANCELLED);
            datingEvent.setUpdatedAt(event.deletedAt());
            datingEventRepository.save(datingEvent);
            log.info("DatingEvent status changed to CANCELLED: meetingUuid={}", event.meetingUuid());

            // 2. 모든 활성 참여자 상태를 WITHDRAWN으로 변경
            List<EventParticipant> activeParticipants = eventParticipantRepository
                    .findByMeetingUuidAndStatus(event.meetingUuid(), ParticipantStatus.ACTIVE);

            for (EventParticipant participant : activeParticipants) {
                participant.setStatus(ParticipantStatus.WITHDRAWN);
                participant.setLeftAt(event.deletedAt());
            }

            if (!activeParticipants.isEmpty()) {
                eventParticipantRepository.saveAll(activeParticipants);
                log.info("Withdrawn {} active participants for deleted meeting: meetingUuid={}",
                    activeParticipants.size(), event.meetingUuid());
            }

            log.info("Successfully processed DatingMeetingDeleted event: meetingUuid={}, withdrawnParticipants={}",
                event.meetingUuid(), activeParticipants.size());

        } catch (Exception e) {
            log.error("Failed to process DatingMeetingDeleted event: {}", event, e);
            throw new RuntimeException("Failed to delete dating event", e);
        }
    }
    
    @Override
    public void handleParticipantJoined(DatingMeetingParticipantJoinedEvent event) {
        log.info("Processing DatingMeetingParticipantJoinedEvent: {}", event);

        try {
            // 1. 중복 참여 방지 - 이미 참여자가 존재하는지 확인
            Optional<EventParticipant> existingParticipant =
                eventParticipantRepository.findByMeetingUuidAndAuthUserId(event.meetingUuid(), event.authUserId());

            if (existingParticipant.isPresent()) {
                log.warn("Participant already exists: meetingUuid={}, authUserId={}",
                    event.meetingUuid(), event.authUserId());
                return;
            }

            // 2. EventParticipant 엔티티 생성 및 저장
            EventParticipant participant = EventParticipant.builder()
                    .meetingUuid(event.meetingUuid())
                    .authUserId(event.authUserId())
                    .gender(event.gender())
                    .status(ParticipantStatus.ACTIVE)
                    .joinedAt(event.joinedAt())
                    .build();

            eventParticipantRepository.save(participant);
            log.info("EventParticipant created: meetingUuid={}, authUserId={}",
                event.meetingUuid(), event.authUserId());

            // 3. DatingEvent 조회 및 참여자 수 업데이트
            DatingEvent datingEvent = datingEventRepository.findByMeetingUuid(event.meetingUuid())
                    .orElseThrow(() -> new IllegalStateException(
                        "DatingEvent not found for meetingUuid: " + event.meetingUuid()));

            // 성별에 따라 참여자 수 증가
            if ("MALE".equals(event.gender())) {
                datingEvent.setCurrentMaleParticipants(datingEvent.getCurrentMaleParticipants() + 1);
            } else if ("FEMALE".equals(event.gender())) {
                datingEvent.setCurrentFemaleParticipants(datingEvent.getCurrentFemaleParticipants() + 1);
            }

            // 4. 정원이 찬 경우 status를 FULL로 변경
            boolean isMaleFull = datingEvent.getCurrentMaleParticipants() >= datingEvent.getMaxMaleParticipants();
            boolean isFemaleFull = datingEvent.getCurrentFemaleParticipants() >= datingEvent.getMaxFemaleParticipants();

            if (isMaleFull && isFemaleFull) {
                datingEvent.setStatus(EventStatus.FULL);
                log.info("DatingEvent status changed to FULL: meetingUuid={}", event.meetingUuid());
            }

            datingEvent.setUpdatedAt(event.joinedAt());
            datingEventRepository.save(datingEvent);

            log.info("Successfully processed DatingMeetingParticipantJoinedEvent: meetingUuid={}, authUserId={}, gender={}, currentMale={}, currentFemale={}",
                event.meetingUuid(), event.authUserId(), event.gender(),
                datingEvent.getCurrentMaleParticipants(), datingEvent.getCurrentFemaleParticipants());

        } catch (Exception e) {
            log.error("Failed to process DatingMeetingParticipantJoinedEvent: {}", event, e);
            throw new RuntimeException("Failed to handle participant joined event", e);
        }
    }

    @Override
    public void handleParticipantLeft(DatingMeetingParticipantLeftEvent event) {
        log.info("Processing DatingMeetingParticipantLeftEvent: {}", event);

        try {
            // 1. EventParticipant 조회
            EventParticipant participant = eventParticipantRepository
                    .findByMeetingUuidAndAuthUserId(event.meetingUuid(), event.authUserId())
                    .orElseThrow(() -> new IllegalStateException(
                        "EventParticipant not found: meetingUuid=" + event.meetingUuid() +
                        ", authUserId=" + event.authUserId()));

            // 이미 탈퇴한 상태라면 스킵
            if (participant.getStatus() == ParticipantStatus.WITHDRAWN) {
                log.warn("Participant already withdrawn: meetingUuid={}, authUserId={}",
                    event.meetingUuid(), event.authUserId());
                return;
            }

            // 2. EventParticipant 상태를 WITHDRAWN으로 변경
            participant.setStatus(ParticipantStatus.WITHDRAWN);
            participant.setLeftAt(event.leftAt());
            eventParticipantRepository.save(participant);
            log.info("EventParticipant withdrawn: meetingUuid={}, authUserId={}",
                event.meetingUuid(), event.authUserId());

            // 3. DatingEvent 조회 및 참여자 수 감소
            DatingEvent datingEvent = datingEventRepository.findByMeetingUuid(event.meetingUuid())
                    .orElseThrow(() -> new IllegalStateException(
                        "DatingEvent not found for meetingUuid: " + event.meetingUuid()));

            // 성별에 따라 참여자 수 감소
            if ("MALE".equals(event.gender())) {
                int currentMale = datingEvent.getCurrentMaleParticipants();
                if (currentMale > 0) {
                    datingEvent.setCurrentMaleParticipants(currentMale - 1);
                }
            } else if ("FEMALE".equals(event.gender())) {
                int currentFemale = datingEvent.getCurrentFemaleParticipants();
                if (currentFemale > 0) {
                    datingEvent.setCurrentFemaleParticipants(currentFemale - 1);
                }
            }

            // 4. FULL 상태였다면 ACTIVE로 변경 (한 쪽이라도 정원이 안 찬 경우)
            boolean isMaleFull = datingEvent.getCurrentMaleParticipants() >= datingEvent.getMaxMaleParticipants();
            boolean isFemaleFull = datingEvent.getCurrentFemaleParticipants() >= datingEvent.getMaxFemaleParticipants();

            if (datingEvent.getStatus() == EventStatus.FULL && !(isMaleFull && isFemaleFull)) {
                datingEvent.setStatus(EventStatus.ACTIVE);
                log.info("DatingEvent status changed to ACTIVE: meetingUuid={}", event.meetingUuid());
            }

            datingEvent.setUpdatedAt(event.leftAt());
            datingEventRepository.save(datingEvent);

            log.info("Successfully processed DatingMeetingParticipantLeftEvent: meetingUuid={}, authUserId={}, gender={}, currentMale={}, currentFemale={}",
                event.meetingUuid(), event.authUserId(), event.gender(),
                datingEvent.getCurrentMaleParticipants(), datingEvent.getCurrentFemaleParticipants());

        } catch (Exception e) {
            log.error("Failed to process DatingMeetingParticipantLeftEvent: {}", event, e);
            throw new RuntimeException("Failed to handle participant left event", e);
        }
    }
}