# Dating Query Service – MVP TODOs

아래 작업은 조회 기능 MVP(리드 모델 조회 + 기본 이벤트 반영)를 빠르게 완성하기 위한 우선순위 목록입니다.

## P0 — 즉시 착수(핵심 조회 동작)
- [ ] 서비스: 이벤트 참여자 조회 구현 (`DatingEventService#getEventParticipants`)
  - ACTIVE 상태만 페이지 조회, `EventParticipantResponse` 매핑
  - 실패 시 404/빈 목록 처리 분기 명확화
- [ ] 서비스: 사용자별 이벤트 조회 구현 (`DatingEventService#getUserEvents`)
  - `EventParticipantRepository.findByAuthUserIdAndStatus(..., pageable)`로 참가 내역 페이지 → 해당 `meetingUuid`들로 이벤트 로드
  - 필요 시 `DatingEventRepository.findByMeetingUuidIn(Collection<UUID>, Pageable)` 추가 또는 참가자 기준 페이지로 `PagedResponse` 구성
- [ ] 검색 개선: `location` 필터 반영
  - 키워드(+대소문자 무시) AND 지역(regex) 조합 쿼리 추가
- [ ] 예외 정리: 404/유효성 오류 공통 처리
  - `NotFoundException` + `@ControllerAdvice`로 404/400 응답 일원화
- [ ] 파라미터 가드: `page>=0`, `1<=size<=100` 강제

## P1 — 이벤트 반영(최소 일관성)
- [ ] 참가 이벤트 처리(`handleParticipantJoined`)
  - 멱등 생성(기존 존재 시 스킵), 상태 ACTIVE, 성별 카운트 증가, 정원 도달 시 `FULL`
- [ ] 탈퇴 이벤트 처리(`handleParticipantLeft`)
  - 상태 WITHDRAWN, 성별 카운트 감소, 필요 시 `ACTIVE`로 롤백
- [ ] 미팅 수정/삭제 처리
  - Updated: 변경 필드만 갱신 + `updatedAt`
  - Deleted: 이벤트 `CANCELLED` 전환(필요 시 참여자 WITHDRAWN)

## P2 — 테스트/운영성
- [ ] 서비스/레포 단위 테스트(JUnit5, Embedded Mongo)
- [ ] 이벤트 핸들러 단위 테스트(조인/탈퇴 카운트/상태 전이)
- [ ] 간단 로깅/메트릭 보강(핵심 경로에 INFO)

## 실행/검증
- 빌드/테스트: `./gradlew clean test`
- 로컬 실행: `./gradlew bootRun` (Kafka `localhost:9092`, Mongo `localhost:27017`)
- 도커 개발 DB: `docker compose up -d mongodb mongo-express`
