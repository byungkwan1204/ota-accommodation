package com.example.accommodation.controller.external;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accommodation.controller.external.response.ExternalStoreWebhookResponse;
import com.example.accommodation.global.error.GlobalExceptionHandler;
import com.example.accommodation.service.external.ExternalStoreSyncService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ExternalStoreWebhookControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ExternalStoreSyncService externalStoreSyncService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(new ExternalStoreWebhookController(externalStoreSyncService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void 외부_숙소_웹훅을_수신한다() throws Exception {
        when(externalStoreSyncService.syncStore(any()))
                .thenReturn(ExternalStoreWebhookResponse.success("EXT-STORE-1001"));

        mockMvc.perform(post("/external/webhooks/stores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "externalId": "EXT-STORE-1001",
                                  "name": "외부 연동 도심 호텔",
                                  "thumbnail": "https://cdn.example.com/external/store-1001.jpg",
                                  "description": "외부 공급사에서 연동된 숙소",
                                  "topRegionName": "서울",
                                  "subRegionName": "중구",
                                  "address": "서울특별시 중구 세종대로 1",
                                  "rooms": [
                                    {
                                      "name": "패밀리룸",
                                      "standardOccupancy": 2,
                                      "maxOccupancy": 4,
                                      "ratePlans": [
                                        {
                                          "saleType": "STAY",
                                          "sellable": true,
                                          "inventories": [
                                            {
                                              "saleDate": "2026-03-25",
                                              "checkIn": "2026-03-25T15:00:00",
                                              "checkOut": "2026-03-26T11:00:00",
                                              "sellPrice": 120000,
                                              "totalCount": 3,
                                              "sellable": true
                                            }
                                          ]
                                        }
                                      ]
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.externalId").value("EXT-STORE-1001"))
                .andExpect(jsonPath("$.result").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("외부 숙소 동기화가 완료되었습니다."));
    }
}
