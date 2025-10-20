package com.grewmeet.dating.datingqueryservice.repository;

import com.grewmeet.dating.datingqueryservice.domain.EventParticipant;
import com.grewmeet.dating.datingqueryservice.domain.ParticipantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventParticipantRepository extends MongoRepository<EventParticipant, String> {
    
    Optional<EventParticipant> findByEventIdAndUserId(Long eventId, Long userId);
    
    List<EventParticipant> findByEventIdAndStatus(Long eventId, ParticipantStatus status);
    
    Page<EventParticipant> findByEventIdAndStatus(Long eventId, ParticipantStatus status, Pageable pageable);
    
    List<EventParticipant> findByUserIdAndStatus(Long userId, ParticipantStatus status);
    
    Page<EventParticipant> findByUserIdAndStatus(Long userId, ParticipantStatus status, Pageable pageable);
    
    long countByEventIdAndStatus(Long eventId, ParticipantStatus status);
    
    void deleteAllByEventId(Long eventId);
}