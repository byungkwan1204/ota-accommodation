package com.example.accommodation.controller.mobile;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accommodation.controller.mobile.request.MobileReservationCancelRequest;
import com.example.accommodation.controller.mobile.request.MobileReservationConfirmRequest;
import com.example.accommodation.controller.mobile.request.MobileReservationCreateRequest;
import com.example.accommodation.controller.mobile.response.MobileReservationCancelResponse;
import com.example.accommodation.controller.mobile.response.MobileReservationConfirmResponse;
import com.example.accommodation.controller.mobile.response.MobileReservationCreateResponse;
import com.example.accommodation.domain.ReservationStatus;
import com.example.accommodation.global.error.GlobalExceptionHandler;
import com.example.accommodation.service.mobile.MobileReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class MobileReservationControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MobileReservationService mobileReservationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(new MobileReservationController(mobileReservationService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void 예약을_생성한다() throws Exception {
        when(mobileReservationService.createReservation(any(MobileReservationCreateRequest.class)))
                .thenReturn(new MobileReservationCreateResponse(1L, "RSV-123456", ReservationStatus.PREPARED, 198000));

        mockMvc.perform(post("/mobile/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ratePlanId": 2001,
                                  "checkIn": "2026-03-23",
                                  "checkOut": "2026-03-25",
                                  "guestCount": 2,
                                  "reserverName": "홍길동",
                                  "reserverPhone": "01012345678"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reservationId").value(1))
                .andExpect(jsonPath("$.status").value("PREPARED"))
                .andExpect(jsonPath("$.totalPrice").value(198000));
    }

    @Test
    void 예약을_확정한다() throws Exception {
        when(mobileReservationService.confirmReservation(any(MobileReservationConfirmRequest.class)))
                .thenReturn(new MobileReservationConfirmResponse(1L, ReservationStatus.CONFIRMED, "예약이 확정되었습니다."));

        mockMvc.perform(post("/mobile/reservations/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reservationId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId").value(1))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.message").value("예약이 확정되었습니다."));
    }

    @Test
    void 예약을_취소한다() throws Exception {
        when(mobileReservationService.cancelReservation(any(), any(MobileReservationCancelRequest.class)))
                .thenReturn(new MobileReservationCancelResponse(1L, ReservationStatus.CANCELED, "예약이 취소되었습니다."));

        mockMvc.perform(delete("/mobile/reservations/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cancelReason": "일정 변경"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId").value(1))
                .andExpect(jsonPath("$.status").value("CANCELED"))
                .andExpect(jsonPath("$.message").value("예약이 취소되었습니다."));
    }
}
