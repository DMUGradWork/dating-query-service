package com.grewmeet.dating.datingqueryservice.service;

import com.grewmeet.dating.datingqueryservice.domain.DatingEvent;
import com.grewmeet.dating.datingqueryservice.dto.response.DatingEventResponse;
import com.grewmeet.dating.datingqueryservice.dto.response.EventParticipantResponse;
import com.grewmeet.dating.datingqueryservice.dto.response.PagedResponse;
import com.grewmeet.dating.datingqueryservice.repository.DatingEventRepository;
import com.grewmeet.dating.datingqueryservice.repository.EventParticipantRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatingEventServiceTest {

    @Mock
    private DatingEventRepository datingEventRepository;

    @Mock
    private EventParticipantRepository eventParticipantRepository;

    @InjectMocks
    private DatingEventServiceImpl service;

    @Nested
    @DisplayName("이벤트 참여자 조회")
    class Participants {
        @Test
        @DisplayName("[RED] ACTIVE 참여자 페이징 반환")
        void getEventParticipants_shouldReturnPagedActiveParticipants() {
            // given
            UUID meetingUuid = UUID.randomUUID();

            // when
            PagedResponse<EventParticipantResponse> result = service.getEventParticipants(meetingUuid);

            // then (미구현이므로 실패 예상)
            assertNotNull(result);
            assertFalse(result.content().isEmpty());
        }
    }

    @Nested
    @DisplayName("사용자별 이벤트 조회")
    class UserEvents {
        @Test
        @DisplayName("[RED] ACTIVE 참가 이벤트 페이징 반환")
        void getUserEvents_shouldReturnPagedUserEvents() {
            // given
            UUID authUserId = UUID.randomUUID();

            // when
            PagedResponse<DatingEventResponse> result = service.getUserEvents(authUserId, 0, 10);

            // then (미구현이므로 실패 예상)
            assertNotNull(result);
            assertFalse(result.content().isEmpty());
        }

        @Test
        @DisplayName("[RED] 파라미터 가드: 음수 페이지는 예외")
        void getUserEvents_shouldValidatePageParameter() {
            // given
            UUID authUserId = UUID.randomUUID();

            // then (미구현: IllegalArgumentException 기대, 현재는 다른 예외 또는 통과)
            assertThrows(IllegalArgumentException.class, () -> service.getUserEvents(authUserId, -1, 10));
        }
    }

    @Nested
    @DisplayName("검색 및 검증")
    class SearchAndValidation {
        @Test
        @DisplayName("[RED] 위치 필터: keyword+location AND 필터링")
        void searchEvents_shouldFilterByKeywordAndLocation() {
            // given
            String keyword = "date";
            String location = "Seoul";

            DatingEvent eventSeoul = DatingEvent.builder()
                    .meetingUuid(UUID.randomUUID())
                    .title("Speed date in Seoul")
                    .description("Fun event")
                    .hostAuthUserId(UUID.randomUUID())
                    .hostNickname("host")
                    .meetingDateTime(LocalDateTime.now().plusDays(1))
                    .location("Seoul")
                    .maxMaleParticipants(5)
                    .maxFemaleParticipants(5)
                    .currentMaleParticipants(1)
                    .currentFemaleParticipants(1)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            DatingEvent eventBusan = DatingEvent.builder()
                    .meetingUuid(UUID.randomUUID())
                    .title("Date night in Busan")
                    .description("Fun event")
                    .hostAuthUserId(UUID.randomUUID())
                    .hostNickname("host")
                    .meetingDateTime(LocalDateTime.now().plusDays(2))
                    .location("Busan")
                    .maxMaleParticipants(5)
                    .maxFemaleParticipants(5)
                    .currentMaleParticipants(2)
                    .currentFemaleParticipants(2)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            List<DatingEvent> events = Arrays.asList(eventSeoul, eventBusan);
            Page<DatingEvent> page = new PageImpl<>(events, PageRequest.of(0, 10), events.size());
            when(datingEventRepository.findByKeyword(eq(keyword), any(Pageable.class))).thenReturn(page);

            // when
            PagedResponse<DatingEventResponse> result = service.searchEvents(keyword, location, 0, 10);

            // then (현재 구현은 location 무시 → Busan 포함되어 실패해야 함)
            assertTrue(result.content().stream().allMatch(r -> r.location().equalsIgnoreCase(location)));
        }
    }
}

