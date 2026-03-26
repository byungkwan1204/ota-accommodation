# api.md

## 문서 목적
- 구현된 API 엔드포인트, 요청 파라미터, 응답 구조 정리

## Mobile

### GET /mobile/stores
- 목적
  - 숙소 목록 요약 조회
- query
  - `region`
  - `checkIn`
  - `checkOut`
  - `guestCount`
  - `cursor`
  - `size`
- response
  - `stores`
    - `storeId`
    - `name`
    - `thumbnail`
    - `minStayPrice`
    - `minDayUsePrice`
  - `nextCursor`
  - `hasNext`

### GET /mobile/stores/{storeId}
- 목적
  - 숙소 상세 조회
- query
  - `checkIn`
  - `checkOut`
  - `guestCount`
- response
  - `storeId`
  - `name`
  - `thumbnail`
  - `description`
  - `topRegionName`
  - `subRegionName`
  - `address`
  - `minStayPrice`
  - `minDayUsePrice`

### GET /mobile/stores/{storeId}/rooms
- 목적
  - 숙소 객실 목록 조회
- query
  - `checkIn`
  - `checkOut`
  - `guestCount`
- response
  - `rooms`
    - `roomId`
    - `name`
    - `standardOccupancy`
    - `maxOccupancy`
    - `dayUse`
      - `ratePlanId`
      - `useTime`
      - `price`
    - `stay`
      - `ratePlanId`
      - `checkIn`
      - `checkOut`
      - `price`

### POST /mobile/reservations
- 목적
  - 가예약 생성
- request
  - `ratePlanId`
  - `checkIn`
  - `checkOut`
  - `guestCount`
  - `reserverName`
  - `reserverPhone`
- response
  - `reservationId`
  - `reservationNumber`
  - `status`
  - `totalPrice`

### POST /mobile/reservations/confirm
- 목적
  - 가예약 확정
- request
  - `reservationId`
- response
  - `reservationId`
  - `status`

### DELETE /mobile/reservations/{id}
- 목적
  - 예약 취소
- request body
  - `cancelReason`
- response
  - `reservationId`
  - `status`

## Partner

### POST /partner/stores
- 목적
  - 숙소 등록
- request
  - `name`
  - `thumbnail`
  - `description`
  - `topRegionName`
  - `subRegionName`
  - `address`
- response
  - `storeId`
  - `message`

### POST /partner/rooms
- 목적
  - 객실 등록
- request
  - `storeId`
  - `name`
  - `standardOccupancy`
  - `maxOccupancy`
- response
  - `roomId`
  - `storeId`
  - `message`

### POST /partner/rateplans
- 목적
  - 요금 정책 등록
- request
  - `roomId`
  - `saleType`
  - `isSellable`
- response
  - `ratePlanId`
  - `roomId`
  - `saleType`
  - `message`

### POST /partner/inventories
- 목적
  - 날짜별 재고 등록
- request
  - `ratePlanId`
  - `saleDate`
  - `checkIn`
  - `checkOut`
  - `sellPrice`
  - `totalCount`
  - `isSellable`
  - `useTime`
- response
  - `inventoryId`
  - `ratePlanId`
  - `saleDate`
  - `message`

## Admin

### GET /admin/stores
- 목적
  - 관리자 숙소 목록 조회
- query
  - `page`
  - `size`
- response
  - `stores`
  - `page`
  - `size`
  - `hasNext`

### GET /admin/stores/{storeId}
- 목적
  - 관리자 숙소 상세 조회
- response
  - 숙소 단건 상세

### GET /admin/reservations
- 목적
  - 관리자 예약 목록 조회
- query
  - `page`
  - `size`
- response
  - `reservations`
  - `page`
  - `size`
  - `hasNext`

### GET /admin/reservations/{reservationId}
- 목적
  - 관리자 예약 상세 조회
- response
  - 예약 단건 상세

## External

### POST /external/webhooks/stores
- 목적
  - 외부 공급사 숙소 웹훅 동기화
- request
  - `externalId`
  - `name`
  - `thumbnail`
  - `description`
  - `topRegionName`
  - `subRegionName`
  - `address`
  - `rooms`
    - `name`
    - `standardOccupancy`
    - `maxOccupancy`
    - `ratePlans`
      - `saleType`
      - `isSellable`
      - `inventories`
        - `saleDate`
        - `checkIn`
        - `checkOut`
        - `sellPrice`
        - `totalCount`
        - `isSellable`
        - `useTime`
- response
  - `externalId`
  - `result`
  - `message`
