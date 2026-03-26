package com.example.accommodation.controller.mobile;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accommodation.controller.mobile.request.MobileStoreDetailRequest;
import com.example.accommodation.controller.mobile.request.MobileStoreListRequest;
import com.example.accommodation.controller.mobile.request.MobileStoreRoomListRequest;
import com.example.accommodation.controller.mobile.response.MobileStoreDetailResponse;
import com.example.accommodation.controller.mobile.response.MobileStoreListResponse;
import com.example.accommodation.controller.mobile.response.MobileStoreRoomListResponse;
import com.example.accommodation.controller.mobile.response.RoomDayUseInfo;
import com.example.accommodation.controller.mobile.response.RoomInfo;
import com.example.accommodation.controller.mobile.response.RoomStayInfo;
import com.example.accommodation.controller.mobile.response.StoreInfo;
import com.example.accommodation.global.error.GlobalExceptionHandler;
import com.example.accommodation.service.mobile.MobileStoreService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class MobileStoreControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MobileStoreService mobileStoreService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(new MobileStoreController(mobileStoreService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void 숙소_목록을_조회한다() throws Exception {
        MobileStoreListResponse response = new MobileStoreListResponse(
                List.of(new StoreInfo(
                        101L,
                        "시티 스테이",
                        "https://cdn.example.com/store/101.jpg",
                        89000,
                        35000
                )),
                101L,
                true
        );

        when(mobileStoreService.findStores(any(MobileStoreListRequest.class))).thenReturn(response);

        mockMvc.perform(get("/mobile/stores")
                        .param("region", "서울")
                        .param("checkIn", "2026-03-23")
                        .param("checkOut", "2026-03-24")
                        .param("guestCount", "2")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stores[0].storeId").value(101))
                .andExpect(jsonPath("$.stores[0].name").value("시티 스테이"))
                .andExpect(jsonPath("$.stores[0].minStayPrice").value(89000))
                .andExpect(jsonPath("$.stores[0].minDayUsePrice").value(35000))
                .andExpect(jsonPath("$.nextCursor").value(101))
                .andExpect(jsonPath("$.hasNext").value(true));
    }

    @Test
    void 숙소_상세를_조회한다() throws Exception {
        MobileStoreDetailResponse response = MobileStoreDetailResponse.builder()
                .storeId(101L)
                .name("시티 스테이")
                .image("https://cdn.example.com/store/101.jpg")
                .description("도심형 비즈니스 숙소")
                .topRegionName("서울")
                .subRegionName("강남구")
                .address("서울특별시 강남구 테헤란로 100")
                .minStayPrice(99000)
                .minDayUsePrice(39000)
                .build();

        when(mobileStoreService.findStoreDetail(any(), any(MobileStoreDetailRequest.class))).thenReturn(response);

        mockMvc.perform(get("/mobile/stores/101")
                        .param("checkIn", "2026-03-23")
                        .param("checkOut", "2026-03-24")
                        .param("guestCount", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.storeId").value(101))
                .andExpect(jsonPath("$.name").value("시티 스테이"))
                .andExpect(jsonPath("$.topRegionName").value("서울"))
                .andExpect(jsonPath("$.subRegionName").value("강남구"))
                .andExpect(jsonPath("$.minStayPrice").value(99000))
                .andExpect(jsonPath("$.minDayUsePrice").value(39000));
    }

    @Test
    void 숙소_객실_목록을_조회한다() throws Exception {
        MobileStoreRoomListResponse response = MobileStoreRoomListResponse.builder()
                .rooms(List.of(
                        RoomInfo.builder()
                                .roomId(1001L)
                                .name("스탠다드 더블")
                                .standardOccupancy(2)
                                .maxOccupancy(4)
                                .dayUse(RoomDayUseInfo.builder()
                                        .ratePlanId(2001L)
                                        .useTime(4)
                                        .price(39000)
                                        .build())
                                .stay(RoomStayInfo.builder()
                                        .ratePlanId(2002L)
                                        .checkIn(LocalDateTime.parse("2026-03-23T15:00:00"))
                                        .checkOut(LocalDateTime.parse("2026-03-24T11:00:00"))
                                        .price(99000)
                                        .build())
                                .build()
                ))
                .build();

        when(mobileStoreService.findStoreRooms(any(), any(MobileStoreRoomListRequest.class))).thenReturn(response);

        mockMvc.perform(get("/mobile/stores/101/rooms")
                        .param("checkIn", "2026-03-23")
                        .param("checkOut", "2026-03-24")
                        .param("guestCount", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rooms[0].roomId").value(1001))
                .andExpect(jsonPath("$.rooms[0].name").value("스탠다드 더블"))
                .andExpect(jsonPath("$.rooms[0].dayUse.price").value(39000))
                .andExpect(jsonPath("$.rooms[0].stay.price").value(99000));
    }
}
