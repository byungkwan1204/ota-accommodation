package com.example.accommodation.controller.partner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accommodation.controller.partner.request.PartnerInventoryCreateRequest;
import com.example.accommodation.controller.partner.request.PartnerRatePlanCreateRequest;
import com.example.accommodation.controller.partner.request.PartnerRoomCreateRequest;
import com.example.accommodation.controller.partner.request.PartnerStoreCreateRequest;
import com.example.accommodation.controller.partner.response.PartnerInventoryCreateResponse;
import com.example.accommodation.controller.partner.response.PartnerRatePlanCreateResponse;
import com.example.accommodation.controller.partner.response.PartnerRoomCreateResponse;
import com.example.accommodation.controller.partner.response.PartnerStoreCreateResponse;
import com.example.accommodation.domain.SaleType;
import com.example.accommodation.global.error.GlobalExceptionHandler;
import com.example.accommodation.service.partner.PartnerStoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class PartnerStoreControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PartnerStoreService partnerStoreService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(new PartnerStoreController(partnerStoreService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void 숙소를_등록한다() throws Exception {
        when(partnerStoreService.createStore(any(PartnerStoreCreateRequest.class)))
                .thenReturn(new PartnerStoreCreateResponse(101L, "숙소가 등록되었습니다."));

        mockMvc.perform(post("/partner/stores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "시티 스테이",
                                  "thumbnail": "https://cdn.example.com/store/101.jpg",
                                  "description": "도심형 비즈니스 숙소",
                                  "topRegionName": "서울",
                                  "subRegionName": "강남구",
                                  "address": "서울특별시 강남구 테헤란로 100"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.storeId").value(101))
                .andExpect(jsonPath("$.message").value("숙소가 등록되었습니다."));
    }

    @Test
    void 객실을_등록한다() throws Exception {
        when(partnerStoreService.createRoom(any(PartnerRoomCreateRequest.class)))
                .thenReturn(new PartnerRoomCreateResponse(1001L, 101L, "객실이 등록되었습니다."));

        mockMvc.perform(post("/partner/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "storeId": 101,
                                  "name": "스탠다드 더블",
                                  "standardOccupancy": 2,
                                  "maxOccupancy": 4
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomId").value(1001))
                .andExpect(jsonPath("$.storeId").value(101))
                .andExpect(jsonPath("$.message").value("객실이 등록되었습니다."));
    }

    @Test
    void 요금정책을_등록한다() throws Exception {
        when(partnerStoreService.createRatePlan(any(PartnerRatePlanCreateRequest.class)))
                .thenReturn(new PartnerRatePlanCreateResponse(2001L, 1001L, SaleType.STAY, "요금 정책이 등록되었습니다."));

        mockMvc.perform(post("/partner/rateplans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roomId": 1001,
                                  "saleType": "STAY",
                                  "isSellable": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ratePlanId").value(2001))
                .andExpect(jsonPath("$.roomId").value(1001))
                .andExpect(jsonPath("$.saleType").value("STAY"))
                .andExpect(jsonPath("$.message").value("요금 정책이 등록되었습니다."));
    }

    @Test
    void 날짜별_재고를_등록한다() throws Exception {
        when(partnerStoreService.createInventory(any(PartnerInventoryCreateRequest.class)))
                .thenReturn(new PartnerInventoryCreateResponse(3001L, 2001L, java.time.LocalDate.parse("2026-03-23"), "재고가 등록되었습니다."));

        mockMvc.perform(post("/partner/inventories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ratePlanId": 2001,
                                  "saleDate": "2026-03-23",
                                  "checkIn": "2026-03-23T15:00:00",
                                  "checkOut": "2026-03-24T11:00:00",
                                  "sellPrice": 99000,
                                  "totalCount": 5,
                                  "isSellable": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inventoryId").value(3001))
                .andExpect(jsonPath("$.ratePlanId").value(2001))
                .andExpect(jsonPath("$.saleDate").value("2026-03-23"))
                .andExpect(jsonPath("$.message").value("재고가 등록되었습니다."));
    }
}
