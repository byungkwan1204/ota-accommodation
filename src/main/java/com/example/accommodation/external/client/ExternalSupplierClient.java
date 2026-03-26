package com.example.accommodation.external.client;

import com.example.accommodation.domain.SaleType;
import com.example.accommodation.external.dto.ExternalInventorySyncData;
import com.example.accommodation.external.dto.ExternalReservationResult;
import com.example.accommodation.external.dto.ExternalRatePlanSyncData;
import com.example.accommodation.external.dto.ExternalRoomSyncData;
import com.example.accommodation.external.dto.ExternalStoreSyncData;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ExternalSupplierClient {

    /**
     * <h4> 외부 숙소 목록을 조회한다 </h4>
     * @return 외부 숙소 목록
     */
    public List<ExternalStoreSyncData> getStores() {
        return List.of(
                new ExternalStoreSyncData(
                        "EXT-STORE-1001",
                        "외부 연동 도심 호텔",
                        "https://cdn.example.com/external/store-1001.jpg",
                        "외부 공급사에서 연동된 숙소",
                        "서울",
                        "중구",
                        "서울특별시 중구 세종대로 1",
                        List.of(
                                new ExternalRoomSyncData(
                                        "패밀리룸",
                                        2,
                                        4,
                                        List.of(
                                                new ExternalRatePlanSyncData(
                                                        SaleType.STAY,
                                                        true,
                                                        List.of(
                                                                new ExternalInventorySyncData(
                                                                        LocalDate.of(2026, 3, 25),
                                                                        LocalDateTime.of(2026, 3, 25, 15, 0),
                                                                        LocalDateTime.of(2026, 3, 26, 11, 0),
                                                                        120000,
                                                                        3,
                                                                        true,
                                                                        null
                                                                ),
                                                                new ExternalInventorySyncData(
                                                                        LocalDate.of(2026, 3, 26),
                                                                        LocalDateTime.of(2026, 3, 26, 15, 0),
                                                                        LocalDateTime.of(2026, 3, 27, 11, 0),
                                                                        125000,
                                                                        3,
                                                                        true,
                                                                        null
                                                                )
                                                        )
                                                ),
                                                new ExternalRatePlanSyncData(
                                                        SaleType.DAY_USE,
                                                        true,
                                                        List.of(
                                                                new ExternalInventorySyncData(
                                                                        LocalDate.of(2026, 3, 25),
                                                                        LocalDateTime.of(2026, 3, 25, 10, 0),
                                                                        LocalDateTime.of(2026, 3, 25, 14, 0),
                                                                        50000,
                                                                        2,
                                                                        true,
                                                                        4
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    /**
     * <h4> 외부 OTA에 예약 생성 요청을 전달한다 </h4>
     * @param externalStoreId 외부 숙소 ID
     * @param reservationNumber 예약 번호
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     * @param guestCount 인원 수
     * @param reserverName 예약자명
     * @param reserverPhone 예약자 연락처
     * @return {@link ExternalReservationResult}
     */
    public ExternalReservationResult createReservation(
            String externalStoreId,
            String reservationNumber,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer guestCount,
            String reserverName,
            String reserverPhone
    ) {
        return ExternalReservationResult.builder()
                .externalReservationId("EXT-RSV-" + externalStoreId + "-" + reservationNumber)
                .build();
    }

    /**
     * <h4> 외부 OTA에 예약 취소 요청을 전달한다 </h4>
     * @param externalReservationId 외부 예약 ID
     */
    public void cancelReservation(String externalReservationId) {
    }
}
