# architecture.md

## 문서 목적
- 현재 코드 기준 시스템 구조, 패키지 구조, 주요 흐름, 동시성 전략 정리

## 1. 전체 구조

```text
Controller
-> Service
-> Repository(interface)
-> Repository Impl
-> MySQL
```

## 2. 클라이언트 분리

```text
mobile
partner
admin
external
```

## 3. 패키지 구조

```text
com.example.accommodation
├─ controller
│  ├─ mobile
│  │  ├─ request
│  │  └─ response
│  ├─ partner
│  │  ├─ request
│  │  └─ response
│  ├─ admin
│  │  ├─ request
│  │  └─ response
│  └─ external
│     ├─ request
│     └─ response
├─ service
│  ├─ mobile
│  │  ├─ policy
│  │  ├─ processor
│  │  └─ validator
│  ├─ partner
│  │  └─ validator
│  ├─ admin
│  └─ external
│     └─ processor
├─ repository
│  ├─ impl
│  └─ model
│     ├─ condition
│     └─ result
├─ domain
├─ external
│  ├─ client
│  └─ dto
├─ global
│  ├─ config
│  └─ error
└─ scheduler
```

## 4. 모바일 조회 구조

### 숙소 목록 조회
```text
MobileStoreController
-> MobileStoreService.findStores
-> DateRangeValidator
-> StoreRepository.findStoresByCondition
-> InventoryRepository.findRatePlanTotalPrice
-> MinPricePolicy
-> MobileStoreListResponse.from
```

### 숙소 상세 조회
```text
MobileStoreController
-> MobileStoreService.findStoreDetail
-> DateRangeValidator
-> StoreRepository.findStoreById
-> InventoryRepository.findRatePlanTotalPrice
-> MinPricePolicy
-> MobileStoreDetailResponse.from
```

### 객실 목록 조회
```text
MobileStoreController
-> MobileStoreService.findStoreRooms
-> DateRangeValidator
-> StoreRepository.findStoreById
-> StoreRepository.findStoreRooms
-> InventoryRepository.findRatePlanInventories
-> StoreRoomPricePolicy
-> MobileStoreRoomListResponse.from
```

## 5. 예약 구조

### 예약 생성
```text
MobileReservationController
-> MobileReservationService.createReservation
-> MobileReservationValidator
-> RatePlanCommandRepository.findStableById
-> InventoryRepository.findRatePlanTotalPrice
-> InventoryReservationProcessor.decreaseInventories
-> Reservation.create
-> ReservationCommandRepository.save
-> ExternalReservationProcessor.createReservation
-> ReservationCommandRepository.save
```

### 예약 확정
```text
MobileReservationController
-> MobileReservationService.confirmReservation
-> ReservationCommandRepository.findById
-> MobileReservationValidator.validateConfirmable
-> reservation.confirm
-> ReservationCommandRepository.save
```

### 예약 취소
```text
MobileReservationController
-> MobileReservationService.cancelReservation
-> ReservationCommandRepository.findById
-> MobileReservationValidator.validateCancelable
-> InventoryReservationProcessor.restoreInventories
-> ExternalReservationProcessor.cancelReservation
-> reservation.cancel
-> ReservationCommandRepository.save
```

### 예약 만료 스케줄러
```text
ReservationExpirationScheduler
-> MobileReservationService.expirePreparedReservations
-> ReservationCommandRepository.findExpiredPreparedReservationIds
-> ReservationExpirationProcessor.expireReservation
-> InventoryReservationProcessor.restoreInventories
-> ExternalReservationProcessor.cancelReservation
-> reservation.cancel
-> ReservationCommandRepository.save
```

## 6. 파트너 구조

```text
PartnerStoreController
-> PartnerStoreService
-> StoreCommandRepository
-> RoomCommandRepository
-> RatePlanCommandRepository
-> InventoryCommandRepository
```

## 7. 관리자 구조

```text
AdminController
-> AdminService
-> StoreRepository
-> ReservationRepository
```

관리자 목록은 page 기반으로 조회

## 8. 외부 연동 구조

### 스케줄 기반 동기화
```text
ExternalStoreSyncScheduler
-> ExternalStoreSyncService.syncStores
-> ExternalSupplierClient
-> ExternalStoreSyncProcessor
-> DB upsert
```

### 웹훅 기반 동기화
```text
ExternalStoreWebhookController
-> ExternalStoreSyncService.syncStore
-> ExternalStoreSyncProcessor
-> DB upsert
```

### 외부 예약 연동
```text
MobileReservationService.createReservation
-> ExternalReservationProcessor
-> ExternalSupplierClient.createReservation

MobileReservationService.cancelReservation
-> ExternalReservationProcessor
-> ExternalSupplierClient.cancelReservation

ReservationExpirationProcessor.expireReservation
-> ExternalReservationProcessor
-> ExternalSupplierClient.cancelReservation
```

## 9. 동시성 처리

### 재고 차감
```sql
update inventories
set remain_count = remain_count - 1,
    sold_count = sold_count + 1
where rate_plan_id = ?
  and sale_date >= ?
  and sale_date < ?
  and remain_count > 0
  and status = 'STABLE'
  and is_sellable = true
```

### 재고 복구
```sql
update inventories
set remain_count = remain_count + 1,
    sold_count = sold_count - 1
where rate_plan_id = ?
  and sale_date >= ?
  and sale_date < ?
  and sold_count > 0
  and status = 'STABLE'
```

### 판정 기준
- 처리 건수와 숙박일수 비교
- 다르면 예외 발생
- 트랜잭션 롤백

### 가예약 전략
- 예약 생성 시 재고 선점
- `PREPARED` 예약에는 만료 시간 존재
- 만료 시 재고 복구
- 외부 OTA 예약/취소 호출은 외부 숙소 예약건일 때만 수행

## 10. 가격 계산 구조

### 숙소 목록 / 상세
- `InventoryRepository.findRatePlanTotalPrice`
- `COUNT(inventory.saleDate) == nights` 조건을 만족하는 숙박 요금제만 합산
- 숙소별 최소 숙박/대실 가격은 `MinPricePolicy`에서 계산

### 객실 목록
- `StoreRepository.findStoreRooms`
- `InventoryRepository.findRatePlanInventories`
- `StoreRoomPricePolicy`
  - 숙박: 전체 판매일 존재 시 합산
  - 대실: 체크인 당일 기준

## 11. 외부 데이터 제공 방식
- 외부 공급사 데이터는 내부 DB에 저장
- 모바일 조회는 내부/외부 구분 없이 DB만 조회
- 외부 숙소는 `StoreType.EXTERNAL`
- 외부 식별자는 `Store.externalId`

## 12. MySQL 기준 구현 포인트
- datasource는 `application.yml` 기준
- DB 이름은 `accomodation`
- `ddl-auto: create`
- `@EntityListeners(AuditingEntityListener.class)` 기반 생성/수정일 자동화
- MySQL 환경에서 안정성이 필요한 일부 조회는 flat fetch 후 애플리케이션 조립 사용

## 13. 인덱스
- `stores(top_region_name, id)`
- `rooms(store_id)`
- `rate_plans(room_id, sale_type)`
- `inventories(rate_plan_id, sale_date)`
- `reservations(status, expires_at)`
