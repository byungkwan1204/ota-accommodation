# domain.md

## 문서 목적
- 핵심 도메인 모델, 필드, 관계, 상태값 정의

## Store

### fields
- id
- name
- externalId
- thumbnail
- description
- topRegionName
- subRegionName
- address
- status
- storeType
- createdAt
- updatedAt

### relationships
- Store 1:N Room

## Room

### fields
- id
- store
- name
- standardOccupancy
- maxOccupancy
- status
- createdAt
- updatedAt

### relationships
- Room N:1 Store
- Room 1:N RatePlan

## RatePlan

### fields
- id
- room
- saleType
- status
- isSellable
- createdAt
- updatedAt

### relationships
- RatePlan N:1 Room
- RatePlan 1:N Inventory

## Inventory

### fields
- id
- ratePlan
- saleDate
- checkIn
- checkOut
- sellPrice
- totalCount
- soldCount
- remainCount
- status
- isSellable
- useTime
- createdAt
- updatedAt

### relationships
- Inventory N:1 RatePlan

### constraints
- unique `(rate_plan_id, sale_date)`

## Reservation

### fields
- id
- reservationNumber
- ratePlanId
- checkIn
- checkOut
- guestCount
- reserverName
- reserverPhone
- totalPrice
- storeType
- externalStoreId
- externalReservationId
- expiresAt
- status
- createdAt
- updatedAt

### relationships
- 직접 FK 연관관계 없이 `ratePlanId`만 보관

## 상태값

### StoreStatus
- STABLE
- DELETED

### RoomStatus
- STABLE
- DELETED

### RatePlanStatus
- STABLE
- DELETED

### InventoryStatus
- STABLE
- DELETED
- CLOSED

### ReservationStatus
- PREPARED
- CONFIRMED
- CANCELED

## 분류값

### SaleType
- STAY
- DAY_USE

### StoreType
- INTERNAL
- EXTERNAL
