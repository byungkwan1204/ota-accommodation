package com.example.accommodation.controller.admin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accommodation.controller.admin.request.AdminReservationDetailRequest;
import com.example.accommodation.controller.admin.request.AdminReservationListRequest;
import com.example.accommodation.controller.admin.request.AdminStoreDetailRequest;
import com.example.accommodation.controller.admin.request.AdminStoreListRequest;
import com.example.accommodation.controller.admin.response.AdminReservationDetailResponse;
import com.example.accommodation.controller.admin.response.AdminReservationListResponse;
import com.example.accommodation.controller.admin.response.AdminReservationInfo;
import com.example.accommodation.controller.admin.response.AdminStoreDetailResponse;
import com.example.accommodation.controller.admin.response.AdminStoreInfo;
import com.example.accommodation.controller.admin.response.AdminStoreListResponse;
import com.example.accommodation.domain.ReservationStatus;
import com.example.accommodation.domain.StoreStatus;
import com.example.accommodation.domain.StoreType;
import com.example.accommodation.global.error.GlobalExceptionHandler;
import com.example.accommodation.service.admin.AdminService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AdminControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AdminService adminService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(new AdminController(adminService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void 관리자_숙소_목록을_조회한다() throws Exception {
        when(adminService.findStores(any(AdminStoreListRequest.class)))
                .thenReturn(AdminStoreListResponse.from(
                        List.of(
                                AdminStoreInfo.builder()
                                        .storeId(1L)
                                        .externalId("EXT-STORE-1001")
                                        .storeType(StoreType.EXTERNAL)
                                        .name("외부 연동 도심 호텔")
                                        .status(StoreStatus.STABLE)
                                        .topRegionName("서울")
                                        .subRegionName("중구")
                                        .createdAt(LocalDateTime.now())
                                        .updatedAt(LocalDateTime.now())
                                        .build()
                        ).stream().map(info -> new com.example.accommodation.repository.model.result.AdminStoreResult(
                                info.storeId(),
                                info.externalId(),
                                info.storeType(),
                                info.name(),
                                null,
                                null,
                                info.topRegionName(),
                                info.subRegionName(),
                                null,
                                info.status(),
                                info.createdAt(),
                                info.updatedAt()
                        )).toList(),
                        1,
                        20,
                        false
                ));

        mockMvc.perform(get("/admin/stores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stores[0].storeId").value(1))
                .andExpect(jsonPath("$.stores[0].storeType").value("EXTERNAL"));
    }

    @Test
    void 관리자_숙소_상세를_조회한다() throws Exception {
        when(adminService.findStore(any(AdminStoreDetailRequest.class)))
                .thenReturn(AdminStoreDetailResponse.builder()
                        .storeId(1L)
                        .externalId("EXT-STORE-1001")
                        .storeType(StoreType.EXTERNAL)
                        .name("외부 연동 도심 호텔")
                        .status(StoreStatus.STABLE)
                        .build());

        mockMvc.perform(get("/admin/stores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.storeId").value(1))
                .andExpect(jsonPath("$.storeType").value("EXTERNAL"));
    }

    @Test
    void 관리자_예약_목록을_조회한다() throws Exception {
        when(adminService.findReservations(any(AdminReservationListRequest.class)))
                .thenReturn(AdminReservationListResponse.builder()
                        .reservations(List.of(
                                AdminReservationInfo.builder()
                                        .reservationId(1L)
                                        .reservationNumber("RSV-123456")
                                        .ratePlanId(2001L)
                                        .status(ReservationStatus.CONFIRMED)
                                        .checkIn(LocalDate.of(2026, 3, 25))
                                        .checkOut(LocalDate.of(2026, 3, 26))
                                        .totalPrice(198000)
                                        .createdAt(LocalDateTime.now())
                                        .build()
                        ))
                        .page(1)
                        .size(20)
                        .hasNext(false)
                        .build());

        mockMvc.perform(get("/admin/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservations[0].reservationId").value(1))
                .andExpect(jsonPath("$.reservations[0].status").value("CONFIRMED"));
    }

    @Test
    void 관리자_예약_상세를_조회한다() throws Exception {
        when(adminService.findReservation(any(AdminReservationDetailRequest.class)))
                .thenReturn(AdminReservationDetailResponse.builder()
                        .reservationId(1L)
                        .reservationNumber("RSV-123456")
                        .status(ReservationStatus.CONFIRMED)
                        .build());

        mockMvc.perform(get("/admin/reservations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId").value(1))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}
