# 성능 검증

## 대상
- 모바일 숙소 목록 조회
- 서비스 경로
  - `MobileStoreService.findStores`
  - `StoreRepository.findStoresByCondition`
  - `InventoryRepository.findRatePlanTotalPrice`
  - `MinPricePolicy.calculateMinPriceByStore`
  - `MobileStoreListResponse.from`

## 목적
- 실제 MySQL 기준 숙소 목록 조회 성능 확인
- 대규모 요금 조회 요청 상황에서 숙소 목록 조회 응답 시간 측정
- 숙소별 숙박/대실 최저가 계산 비용과 DB 조회 비용 확인

## 검증 환경
- Java 21
- Spring Boot 3
- Gradle
- MySQL 8
- 데이터베이스
  - `accomodation`
- datasource
  - `jdbc:mysql://localhost:3306/accomodation`
- 성능 테스트 클래스
  - `src/test/java/com/example/accommodation/performance/MobileStoreSearchPerformanceTest.java`

## 입력 데이터
- 총 숙소 데이터 수
  - `100`
- 총 객실 데이터 수
  - `500`
- 총 요금제 데이터 수
  - `1,000`
- 총 인벤토리 데이터 수
  - `20,000`
- 숙소당 객실 수
  - `5`
- 객실당 요금제 수
  - `2`
  - `STAY 1`
  - `DAY_USE 1`
- 요금제당 인벤토리 수
  - `20`
- 조회 조건
  - 지역: `서울`
  - 체크인: `2026-04-01`
  - 체크아웃: `2026-04-03`
  - 인원 수: `2`
  - size: `100`
- 순차 반복 수
  - `100`
- 동시 요청 수
  - `30`

## 반영한 인덱스
- `stores(top_region_name, id)`
- `rooms(store_id)`
- `rate_plans(room_id, sale_type)`
- `inventories(rate_plan_id, sale_date)`
- `reservations(status, expires_at)`

## 측정 결과
- 순차 평균 응답 시간
  - `15.463 ms`
- 순차 처리량
  - `64.67 req/s`
- 동시 평균 응답 시간
  - `57.802 ms`
- 동시 최대 응답 시간
  - `83.555 ms`

## 결과 원문
```text
PERF_DB_RESULT sequentialAvgMs=15.463 sequentialThroughputPerSec=64.67 concurrentAvgMs=57.802 concurrentMaxMs=83.555 storeCount=100 roomCount=500 inventoryCount=20000 ratePlanCount=1000
```

## 판단
- 실제 MySQL 기준 숙소 `100`, 객실 `500`, 인벤토리 `20,000`건 환경에서도 모바일 숙소 목록 조회 안정적
- 숙소 요약 정보와 숙박/대실 최저가를 함께 계산하는 구조에서도 순차 평균 `15.463 ms` 유지
- 동시 요청 `30`건 기준 평균 응답 시간 `57.802 ms`, 최대 응답 시간 `83.555 ms`
- 현재 조회 규모에서는 실DB 기준으로도 응답 시간 증가 폭 제한적
- 현재 규모의 대규모 요금 조회 대응 가능 수준

## 해석
- 모바일 숙소 목록 조회는 DB 조회와 최저가 계산을 함께 수행하는 구조
- 숙박 최저가는 `COUNT(inventory.sale_date) = nights` 조건을 만족한 요금제만 대상
- 대실 최저가는 체크인 당일 판매 가능한 요금제만 대상
- 현재 수치는 애플리케이션 레이어만이 아니라 실제 MySQL I/O를 포함한 결과

## 한계
- 단일 로컬 환경 기준 측정
- 네트워크 홉, 별도 WAS 노드, 운영 커넥션 풀 설정 미포함
- 부하 테스트 대상은 모바일 숙소 목록 조회 한 가지
- 예약 생성/취소 동시성 부하 테스트는 별도 수행 필요

## 후속 권장
- `GET /mobile/stores/{storeId}` 상세 조회 실DB 성능 측정 추가
- `GET /mobile/stores/{storeId}/rooms` 객실 목록 조회 실DB 성능 측정 추가
- 예약 생성/취소 API 동시성 부하 테스트 추가
- MySQL 실행 계획 기반 인덱스 사용 여부 확인
