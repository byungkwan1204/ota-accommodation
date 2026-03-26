package com.example.accommodation.service.mobile.processor;

import com.example.accommodation.global.error.BadRequestException;
import com.example.accommodation.repository.InventoryCommandRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryReservationProcessor {

    private final InventoryCommandRepository inventoryCommandRepository;

    /**
     * <h4> 예약 재고를 차감한다 </h4>
     * @param ratePlanId 요금제 ID
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     */
    public void decreaseInventories(Long ratePlanId, LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        long updatedCount = inventoryCommandRepository.decreaseRemainCount(ratePlanId, checkIn, checkOut);

        if (updatedCount != nights) {
            throw new BadRequestException(
                    "예약 가능한 재고가 없습니다.",
                    new IllegalStateException(
                            "ratePlanId=" + ratePlanId
                                    + ", checkIn=" + checkIn
                                    + ", checkOut=" + checkOut
                                    + ", nights=" + nights
                                    + ", updatedCount=" + updatedCount
                    )
            );
        }
    }

    /**
     * <h4> 예약 재고를 복구한다 </h4>
     * @param ratePlanId 요금제 ID
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     */
    public void restoreInventories(Long ratePlanId, LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        long updatedCount = inventoryCommandRepository.restoreRemainCount(ratePlanId, checkIn, checkOut);

        if (updatedCount != nights) {
            throw new BadRequestException(
                    "재고 복구에 실패했습니다.",
                    new IllegalStateException(
                            "ratePlanId=" + ratePlanId
                                    + ", checkIn=" + checkIn
                                    + ", checkOut=" + checkOut
                                    + ", nights=" + nights
                                    + ", updatedCount=" + updatedCount
                    )
            );
        }
    }
}
