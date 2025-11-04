# Dating Query Service – MVP TODOs (최우선)

MVP에서는 "최소 동작 보장"에 집중합니다. 아래 3가지가 완료되면 MVP 기준 충족으로 간주합니다.

## P0 — 최소 기능 (우선 완료)
- [x] 이벤트 목록 조회 동작 확인 (GET `/events`)
  - 빈 DB면 `content=[]`, 200 OK 반환
  - 페이지네이션 파라미터 가드: `page>=0`, `1<=size<=100`
- [ ] 이벤트 상세 조회 동작 확인 (GET `/events/{meetingUuid}`)
  - 존재 시 200 OK, 미존재 시 404 Not Found
  - 공통 예외 처리로 일관된 에러 바디 반환
- [x] 사용자별 이벤트 목록 조회 구현 (GET `/users/me/events`, 헤더 `X-User-Id`)
  - 사용자가 ACTIVE 상태로 참여 중인 이벤트를 `PagedResponse<DatingEventResponse>`로 반환
  - 정렬/페이지 메타 정상

## 구현 작업
- [x] 서비스: `DatingEventServiceImpl#getUserEvents(UUID, int, int)` 구현
  - `EventParticipantRepository.findByAuthUserIdAndStatus(authUserId, ACTIVE, pageable)`로 참여 내역 조회
  - 조회된 `meetingUuid` 목록으로 `DatingEvent` 로드 → `DatingEventResponse` 매핑
  - 필요 시 레포 보강: `Page<DatingEvent> findByMeetingUuidIn(List<UUID> uuids, Pageable pageable)`
- [x] 페이지 파라미터 검증 (`page>=0`, `1<=size<=100`) - getUserEvents에 적용됨
- [ ] 이벤트 참여자 목록 조회 구현 (GET `/events/{meetingUuid}/participants`)
  - `DatingEventServiceImpl#getEventParticipants` 구현 필요
  - ACTIVE 상태 참여자만 반환
- [ ] 이벤트 검색 location 필터링 개선
  - `searchEvents`에서 keyword와 location AND 조건 적용
  - 현재는 keyword만 사용, location은 무시됨
- [ ] 예외/검증 공통화
  - `NotFoundException` + `@ControllerAdvice`로 404/400 응답 일원화
  - [x] 모든 API에 페이지 파라미터 가드 일관 적용 (getEvents, searchEvents, getUserEvents)

## 테스트 (스모크 우선)
- [ ] Service 단위 테스트 실행 및 GREEN 만들기
  - [x] `DatingEventServiceTest.java` TDD RED 단계 작성 완료
  - [ ] 미구현 메서드(`getEventParticipants`) 구현 후 테스트 통과시키기
  - [ ] `searchEvents` location 필터링 테스트 통과시키기
- [ ] Controller(MockMvc):
  - `GET /events` 200 + JSON 구조
  - `GET /events/{uuid}` 404 시나리오
  - `GET /users/me/events` 200 + JSON 구조 (헤더 `X-User-Id`)

## 실행/검증
- 빌드/테스트: `./gradlew clean test`
- 로컬 실행: `./gradlew bootRun` (Mongo `localhost:27017`)
- 도커 개발 DB: `docker compose up -d mongodb mongo-express`

## P1 — 후순위(필요 시)
- [ ] 사용자가 주최(Host)한 이벤트 목록 조회 (GET `/users/me/hosted-events`, 헤더 `X-User-Id`)
  - 레포 보강: `Page<DatingEvent> findByHostAuthUserId(UUID hostAuthUserId, Pageable pageable)`
