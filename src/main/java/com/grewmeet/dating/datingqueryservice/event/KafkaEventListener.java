package com.grewmeet.dating.datingqueryservice.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grewmeet.dating.datingqueryservice.event.schema.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventListener {

    private final DatingEventHandler eventHandler;
    private final ObjectMapper objectMapper;
    
    @KafkaListener(topics = "grewmeet.dating.meeting.created", groupId = "dating-query-service-v2")
    public void handleDatingMeetingCreated(String eventJson) {
        try {
            log.info("Received DatingMeetingCreated event: {}", eventJson);

            DatingMeetingCreated event = objectMapper.readValue(eventJson, DatingMeetingCreated.class);

            eventHandler.handleMeetingCreated(event);
            log.info("Successfully processed DatingMeetingCreated event: {}", event.meetingUuid());
        } catch (Exception e) {
            log.error("Failed to process DatingMeetingCreated event: {}", eventJson, e);
            throw new RuntimeException("Failed to process DatingMeetingCreated event", e);
        }
    }

    @KafkaListener(topics = "grewmeet.dating.meeting.updated", groupId = "dating-query-service-v2")
    public void handleDatingMeetingUpdated(String eventJson) {
        try {
            log.info("Received DatingMeetingUpdated event: {}", eventJson);

            DatingMeetingUpdated event = objectMapper.readValue(eventJson, DatingMeetingUpdated.class);

            eventHandler.handleMeetingUpdated(event);
            log.info("Successfully processed DatingMeetingUpdated event: {}", event.meetingUuid());
        } catch (Exception e) {
            log.error("Failed to process DatingMeetingUpdated event: {}", eventJson, e);
            throw new RuntimeException("Failed to process DatingMeetingUpdated event", e);
        }
    }

    @KafkaListener(topics = "grewmeet.dating.meeting.deleted", groupId = "dating-query-service-v2")
    public void handleDatingMeetingDeleted(String eventJson) {
        try {
            log.info("Received DatingMeetingDeleted event: {}", eventJson);

            DatingMeetingDeleted event = objectMapper.readValue(eventJson, DatingMeetingDeleted.class);

            eventHandler.handleMeetingDeleted(event);
            log.info("Successfully processed DatingMeetingDeleted event: {}", event.meetingUuid());
        } catch (Exception e) {
            log.error("Failed to process DatingMeetingDeleted event: {}", eventJson, e);
            throw new RuntimeException("Failed to process DatingMeetingDeleted event", e);
        }
    }

    @KafkaListener(topics = "grewmeet.dating.participant.joined", groupId = "dating-query-service-v2")
    public void handleParticipantJoined(String eventJson) {
        try {
            log.info("Received DatingMeetingParticipantJoinedEvent: {}", eventJson);

            DatingMeetingParticipantJoinedEvent event = objectMapper.readValue(eventJson, DatingMeetingParticipantJoinedEvent.class);

            eventHandler.handleParticipantJoined(event);
            log.info("Successfully processed DatingMeetingParticipantJoinedEvent: meetingUuid={}, authUserId={}",
                    event.meetingUuid(), event.authUserId());
        } catch (Exception e) {
            log.error("Failed to process DatingMeetingParticipantJoinedEvent: {}", eventJson, e);
            throw new RuntimeException("Failed to process DatingMeetingParticipantJoinedEvent", e);
        }
    }

    @KafkaListener(topics = "grewmeet.dating.participant.left", groupId = "dating-query-service-v2")
    public void handleParticipantLeft(String eventJson) {
        try {
            log.info("Received DatingMeetingParticipantLeftEvent: {}", eventJson);

            DatingMeetingParticipantLeftEvent event = objectMapper.readValue(eventJson, DatingMeetingParticipantLeftEvent.class);

            eventHandler.handleParticipantLeft(event);
            log.info("Successfully processed DatingMeetingParticipantLeftEvent: meetingUuid={}, authUserId={}",
                    event.meetingUuid(), event.authUserId());
        } catch (Exception e) {
            log.error("Failed to process DatingMeetingParticipantLeftEvent: {}", eventJson, e);
            throw new RuntimeException("Failed to process DatingMeetingParticipantLeftEvent", e);
        }
    }
}