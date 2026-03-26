package com.example.accommodation.service.mobile.policy;

import com.example.accommodation.domain.SaleType;
import com.example.accommodation.repository.model.result.RatePlanPriceResult;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class MinPricePolicy {

    /**
     * <h4> 숙소별 최저 판매 금액을 계산한다 </h4>
     * @param ratePlanPrices {@link RatePlanPriceResult}
     * @return storeId -> minRatePlanPrice
     */
    public Map<Long, StoreMinPriceResult> calculateMinPriceByStore(List<RatePlanPriceResult> ratePlanPrices) {
        return ratePlanPrices.stream()
                .collect(Collectors.groupingBy(
                        RatePlanPriceResult::getStoreId,
                        LinkedHashMap::new,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                prices -> StoreMinPriceResult.builder()
                                        .minStayPrice(minPrice(prices, SaleType.STAY))
                                        .minDayUsePrice(minPrice(prices, SaleType.DAY_USE))
                                        .build()
                        )
                ));
    }

    private Integer minPrice(List<RatePlanPriceResult> prices, SaleType saleType) {
        return prices.stream()
                .filter(price -> price.getSaleType() == saleType)
                .min(Comparator.comparing(RatePlanPriceResult::getTotalPrice))
                .map(RatePlanPriceResult::getTotalPrice)
                .orElse(null);
    }
}
