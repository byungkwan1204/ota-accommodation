# skills.md

## 문서 목적
- 프로젝트에 적용한 기술 스택과 구현 방식 정리

## 사용 기술
- Java 21
- Spring Boot 3
- Spring Web
- Spring Validation
- Spring Data JPA
- QueryDSL
- MySQL 8
- Gradle
- Swagger / SpringDoc
- Lombok

## 데이터 접근 방식
- 저장은 JPA 사용
- 조회는 QueryDSL 사용
- 검색 조건은 condition record 사용
- 응답용 조회 모델은 result record 사용
- MySQL 환경에서 안정성이 필요한 일부 조회는 flat fetch 후 애플리케이션 조립 사용

## 페이지 전략
- mobile
  - cursor 기반
  - `cursor`, `size`
  - `nextCursor`, `hasNext`
- admin
  - page 기반
  - `page`, `size`
  - `hasNext`

## 동시성 처리 방식
- reservation 생성 시 bulk conditional update 사용
- `remain_count > 0` 조건으로 재고 차감
- 처리 건수와 숙박일수 비교
- 실패 시 예외 발생 및 트랜잭션 롤백
- 취소 및 만료 처리 시 bulk update로 재고 복구

## 코드 작성 방식
- request / response는 record 사용
- response 내부 static factory method 사용
- entity / response는 `@Builder` 사용
- public 메서드는 JavaDoc 사용
- `<h4>` 형식의 기능 주석 사용
- 중요한 내부 로직에는 `//` 주석 사용
- Stream API 기반 계산 사용
- 전역 예외 처리기에서만 `log.error` 로깅

## DB 설정
- datasource는 `application.yml` 사용
- DB 이름은 `accomodation`
- `ddl-auto: create`

## 인덱스
- `stores(top_region_name, id)`
- `rooms(store_id)`
- `rate_plans(room_id, sale_type)`
- `inventories(rate_plan_id, sale_date)`
- `reservations(status, expires_at)`
