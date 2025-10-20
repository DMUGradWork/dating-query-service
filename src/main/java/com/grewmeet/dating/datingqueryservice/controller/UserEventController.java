package com.grewmeet.dating.datingqueryservice.controller;

import com.grewmeet.dating.datingqueryservice.dto.response.DatingEventResponse;
import com.grewmeet.dating.datingqueryservice.dto.response.PagedResponse;
import com.grewmeet.dating.datingqueryservice.service.DatingEventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/users/me/events")
@RequiredArgsConstructor
public class UserEventController {

    private final DatingEventService datingEventService;

    @GetMapping
    public ResponseEntity<PagedResponse<DatingEventResponse>> getUserEvents(
            @RequestHeader("X-User-Id") UUID authUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /users/me/events - authUserId: {}, page: {}, size: {}", authUserId, page, size);

        PagedResponse<DatingEventResponse> response =
                datingEventService.getUserEvents(authUserId, page, size);
        return ResponseEntity.ok(response);
    }
}
