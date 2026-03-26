package com.example.accommodation.service.external;

import com.example.accommodation.controller.external.request.ExternalStoreWebhookRequest;
import com.example.accommodation.controller.external.response.ExternalStoreWebhookResponse;
import com.example.accommodation.external.client.ExternalSupplierClient;
import com.example.accommodation.external.dto.ExternalStoreSyncData;
import com.example.accommodation.service.external.processor.ExternalStoreSyncProcessor;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExternalStoreSyncService {

    private final ExternalSupplierClient externalSupplierClient;
    private final ExternalStoreSyncProcessor externalStoreSyncProcessor;

    /**
     * <h4> 외부 숙소 정보를 동기화한다 </h4>
     */
    @Transactional
    public void syncStores() {
        // 외부 공급사 숙소 데이터를 조회한다.
        List<ExternalStoreSyncData> externalStores = externalSupplierClient.getStores();

        // 조회한 외부 숙소 데이터를 순회하며 upsert 한다.
        externalStores.forEach(externalStoreSyncProcessor::syncStore);
    }

    /**
     * <h4> 외부 숙소 웹훅을 수신하여 동기화한다 </h4>
     * @param request {@link ExternalStoreWebhookRequest}
     * @return {@link ExternalStoreWebhookResponse}
     */
    @Transactional
    public ExternalStoreWebhookResponse syncStore(ExternalStoreWebhookRequest request) {
        // 웹훅 요청 데이터를 외부 동기화 데이터로 변환한다.
        ExternalStoreSyncData externalStore = request.toSyncData();

        // 변환한 외부 숙소 데이터를 upsert 한다.
        externalStoreSyncProcessor.syncStore(externalStore);

        // 처리 결과를 응답으로 조립한다.
        return ExternalStoreWebhookResponse.success(request.externalId());
    }
}
