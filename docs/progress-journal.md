# Progress Journal

## Day 1

### 수행 내용
- 프로젝트 기본 구조 설정
- Java 21, Spring Boot 3, Gradle, MySQL 기반 개발 환경 정리
- 빠른 구현을 위한 레이어드 아키텍처 채택
- `controller -> service -> repository(interface) -> impl` 기준 패키지 구조 분리

### 의사결정
- 소규모 프로젝트에서 빠른 구현과 명확한 책임 분리 우선
- 복잡한 구조보다 실무적으로 익숙하고 구현 속도가 빠른 레이어드 아키텍처 선택

## Day 2

### 수행 내용
- OTA 숙박 플랫폼 핵심 도메인 정의
- `Store`, `Room`, `RatePlan`, `Inventory`, `Reservation` 중심 모델링
- 도메인 간 연관관계 정리
  - `Store (1) : Room (N)`
  - `Room (1) : RatePlan (N)`
  - `RatePlan (1) : Inventory (N)`
- 상태값과 판매 가능 여부를 포함한 엔티티 확장

### 의사결정
- 조회와 예약 흐름의 중심이 되는 도메인 우선 구현 범위 포함
- 숙소, 객실, 요금제, 재고, 예약 분리를 통한 모바일 조회와 예약 트랜잭션 자연스러운 표현 방향 선택

## Day 3

### 수행 내용
- 모바일, 파트너, 관리자, 외부 연동 클라이언트 기준 컨트롤러와 서비스 경계 정리
- QueryDSL 기반 조회 구조 설계
- 숙소 목록 조회, 숙소 상세 조회, 객실 목록 조회 분리 방향으로 API 역할 정리
- Inventory 기반 최저가 계산 규칙 정리

### 의사결정
- 숙소 목록은 요약 정보와 최저가만 제공하고, 상세와 객실 목록은 별도 API로 분리하는 방향 선택
- 숙박 가격은 기간 전체 재고 존재 시 합산, 대실 가격은 체크인 당일 기준으로 계산하는 규칙 채택

## Day 4

### 수행 내용
- Partner API 구현
  - `POST /partner/stores`
  - `POST /partner/rooms`
  - `POST /partner/rateplans`
  - `POST /partner/inventories`
- 파트너가 숙소, 객실, 요금 정책, 날짜별 재고를 직접 등록할 수 있는 구조 구성
- 파트너 입력 검증 로직 validator 분리

### 의사결정
- 파트너 데이터 생성과 모바일 조회 연결 구조를 핵심 흐름으로 판단
- 수정과 삭제보다 생성 흐름 우선 완성 방향 선택

## Day 5

### 수행 내용
- Mobile API 구현
  - `GET /mobile/stores`
  - `GET /mobile/stores/{storeId}`
  - `GET /mobile/stores/{storeId}/rooms`
  - `POST /mobile/reservations`
  - `POST /mobile/reservations/confirm`
  - `DELETE /mobile/reservations/{id}`
- 숙소 목록/상세/객실 목록 조회와 예약 생성/확정/취소 흐름 구현
- 조건부 bulk update 기반 재고 차감 처리
- 가예약 만료 시간 기반 예약 흐름 정리
- 외부 숙소 가예약 생성 및 만료 취소 흐름 반영

### 의사결정
- 동시 예약 상황을 고려한 `update ... where remain_count > 0` 방식 채택
- 예약 생성 시 부분 성공 방지를 위한 트랜잭션과 처리 건수 비교 방식 사용

## Day 6

### 수행 내용
- Admin API 구현
  - `GET /admin/stores`
  - `GET /admin/stores/{storeId}`
  - `GET /admin/reservations`
  - `GET /admin/reservations/{reservationId}`
- External Sync 기능 구현
  - 스케줄 기반 동기화
  - 웹훅 기반 단건 동기화
- 외부 공급사 데이터를 내부 `Store / Room / RatePlan / Inventory` 구조로 upsert 하도록 구성

### 의사결정
- Admin 조회 기능 포함을 통한 시스템 완성도 강화 방향 선택
- External Supplier 연동에서 모바일 조회가 DB만 보도록 외부 API 결과를 내부 DB에 동기화하는 구조 선택

## Day 7

### 수행 내용
- API 통합 테스트 수행
- 실제 MySQL 기준 주요 API 흐름 검증
- 객실 목록 조회의 MySQL 환경 `ResultSet closed` 이슈 확인 및 QueryDSL 계층형 변환 로직을 flat fetch 후 애플리케이션 조립 방식으로 보완
- 모바일 숙소 목록 조회 성능 테스트 작성 및 측정 결과 문서화
- Swagger, 아키텍처 문서, API 명세, 도메인 문서, 성능 검증 문서, 과정 기록서 정리

### 의사결정
- 최종 단계에서 기능 추가보다 검증과 문서 정합성 확보 우선
- 실제 DB 기준 검증에서 발견한 문제는 코드 우선 수정 후 최종 문서에는 수정된 구조만 반영
