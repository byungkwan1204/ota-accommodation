package com.example.accommodation.service.partner.validator;

import com.example.accommodation.controller.partner.request.PartnerRoomCreateRequest;
import com.example.accommodation.global.error.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class PartnerRoomValidator {

    /**
     * <h4> 객실 생성 요청을 검증한다 </h4>
     * @param request {@link PartnerRoomCreateRequest}
     */
    public void validateCreate(PartnerRoomCreateRequest request) {
        if (request.standardOccupancy() > request.maxOccupancy()) {
            throw new BadRequestException(
                    "기준 인원은 최대 수용 인원보다 클 수 없습니다.",
                    new IllegalArgumentException(
                            "standardOccupancy=" + request.standardOccupancy()
                                    + ", maxOccupancy=" + request.maxOccupancy()
                    )
            );
        }
    }
}
