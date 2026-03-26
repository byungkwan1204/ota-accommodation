package com.example.accommodation.controller.partner.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "파트너 숙소 등록 요청")
public record PartnerStoreCreateRequest(

        @Schema(description = "숙소명", example = "시티 스테이")
        @NotBlank(message = "숙소명은 필수 입력 값 입니다.")
        String name,

        @Schema(description = "썸네일 이미지", example = "https://cdn.example.com/store/101.jpg")
        String thumbnail,

        @Schema(description = "숙소 설명", example = "도심형 비즈니스 숙소")
        String description,

        @Schema(description = "상위 지역명", example = "서울")
        @NotBlank(message = "상위 지역명은 필수 입력 값 입니다.")
        String topRegionName,

        @Schema(description = "하위 지역명", example = "강남구")
        @NotBlank(message = "하위 지역명은 필수 입력 값 입니다.")
        String subRegionName,

        @Schema(description = "주소", example = "서울특별시 강남구 테헤란로 100")
        @NotBlank(message = "주소는 필수 입력 값 입니다.")
        String address
) {
}
