# agent.md

## 문서 목적
- 프로젝트 전반에 공통 적용하는 개발 기준 정의
- 코드 작성 스타일, 계층 책임, 동시성 처리 원칙 정리

## 프로젝트 범위
- OTA 숙박 플랫폼 백엔드
- 구현 클라이언트
  - `mobile`
  - `partner`
  - `admin`
  - `external`

## 계층 원칙
- `controller -> service -> repository(interface) -> impl`
- service는 orchestration만 담당
- repository는 도메인 기준으로 분리
- controller와 service는 client 기준으로 분리

## 객체 구성 원칙
- request / response는 Java record 사용
- response 생성은 response 내부 static factory method 사용
- entity 생성은 entity 내부 static factory method 사용
- search condition은 `repository/model/condition` record로 분리
- query result는 `repository/model/result` record로 분리

## 코드 스타일
- Lombok 사용
- entity와 response에 `@Builder` 사용
- public 메서드는 JavaDoc 사용
- 기능 주석 형식은 `/** <h4> 기능 명세 </h4> */`
- 중요한 내부 로직 위에는 `//` 주석 사용
- Stream API 기반 계산 우선
- 에러 메시지는 한국어 사용

## 로깅 및 예외 처리
- 비즈니스 로직에서 직접 로그를 남기지 않음
- 예외 메시지와 cause를 담아 throw
- 전역 예외 처리기에서 `log.error`로 로깅

## 조회 원칙
- 모바일 목록 조회는 cursor 기반 페이징
- 관리자 목록 조회는 page 기반 페이징
- `join on`에는 관계만 두고 필터는 `where`로 분리
- MySQL 환경에서 불안정한 계층형 조회는 flat fetch 후 애플리케이션 조립 사용

## 가격 계산 원칙
- 숙박 가격은 `checkIn ~ checkOut` 기간의 모든 판매일이 존재할 때만 합산
- 대실 가격은 `saleDate == checkIn` 기준으로 계산
- 숙소 목록/상세는 숙소별 최저가 계산
- 객실 목록은 객실별 숙박/대실 판매 금액 계산

## 동시성 원칙
- 재고 차감은 bulk conditional update 사용
- `update ... where remain_count > 0` 방식 사용
- 처리 건수와 숙박일수 비교로 성공 여부 판정
- 실패 시 예외 발생 후 트랜잭션 롤백

## 예약 원칙
- `POST /mobile/reservations`는 가예약 생성
- 가예약 생성 시 내부 재고 선점
- 외부 숙소 예약건인 경우 외부 OTA 예약 요청
- `PREPARED` 예약에는 만료 시간 저장
- 만료 스케줄러가 만료 예약 재고 복구 및 외부 OTA 취소 처리

## 외부 연동 원칙
- 외부 공급사 데이터는 내부 DB에 저장 후 조회
- 모바일 조회는 DB만 사용
- 외부 숙소는 `StoreType.EXTERNAL`
- 외부 식별자는 `Store.externalId`
