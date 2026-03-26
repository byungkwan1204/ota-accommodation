package com.example.accommodation.scheduler;

import com.example.accommodation.service.external.ExternalStoreSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExternalStoreSyncScheduler {

    private final ExternalStoreSyncService externalStoreSyncService;

    /**
     * <h4> 외부 숙소 정보를 주기적으로 동기화한다 </h4>
     */
    @Scheduled(fixedDelay = 600000)
    public void syncStores() {
        externalStoreSyncService.syncStores();
    }
}
