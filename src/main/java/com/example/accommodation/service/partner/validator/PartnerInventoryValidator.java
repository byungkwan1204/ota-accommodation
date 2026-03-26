package com.example.accommodation.service.partner.validator;

import com.example.accommodation.controller.partner.request.PartnerInventoryCreateRequest;
import com.example.accommodation.domain.RatePlan;
import com.example.accommodation.domain.SaleType;
import com.example.accommodation.global.error.BadRequestException;
import com.example.accommodation.repository.InventoryCommandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PartnerInventoryValidator {

    private final InventoryCommandRepository inventoryCommandRepository;

    /**
     * <h4> 재고 생성 요청을 검증한다 </h4>
     * @param ratePlan {@link RatePlan}
     * @param request {@link PartnerInventoryCreateRequest}
     */
    public void validateCreate(RatePlan ratePlan, PartnerInventoryCreateRequest request) {

        if (!request.checkIn().isBefore(request.checkOut())) {
            throw new BadRequestException(
                    "입실 일시는 퇴실 일시보다 이전이어야 합니다.",
                    new IllegalArgumentException("checkIn=" + request.checkIn() + ", checkOut=" + request.checkOut())
            );
        }

        if (inventoryCommandRepository.existsByRatePlanIdAndSaleDate(ratePlan.getId(), request.saleDate())) {
            throw new BadRequestException(
                    "이미 등록된 판매 일자입니다.",
                    new IllegalStateException("ratePlanId=" + ratePlan.getId() + ", saleDate=" + request.saleDate())
            );
        }

        if (ratePlan.getSaleType() == SaleType.DAY_USE && request.useTime() == null) {
            throw new BadRequestException(
                    "대실 이용 시간은 필수 입력 값 입니다.",
                    new IllegalArgumentException("saleType=" + ratePlan.getSaleType() + ", useTime=null")
            );
        }

        if (ratePlan.getSaleType() == SaleType.STAY && request.useTime() != null) {
            throw new BadRequestException(
                    "숙박 상품에는 대실 이용 시간을 입력할 수 없습니다.",
                    new IllegalArgumentException("saleType=" + ratePlan.getSaleType() + ", useTime=" + request.useTime())
            );
        }
    }
}
