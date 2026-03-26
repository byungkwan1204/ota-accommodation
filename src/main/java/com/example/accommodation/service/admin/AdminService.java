package com.example.accommodation.service.admin;

import com.example.accommodation.controller.admin.request.AdminReservationDetailRequest;
import com.example.accommodation.controller.admin.request.AdminReservationListRequest;
import com.example.accommodation.controller.admin.request.AdminStoreDetailRequest;
import com.example.accommodation.controller.admin.request.AdminStoreListRequest;
import com.example.accommodation.controller.admin.response.AdminReservationDetailResponse;
import com.example.accommodation.controller.admin.response.AdminReservationListResponse;
import com.example.accommodation.controller.admin.response.AdminStoreDetailResponse;
import com.example.accommodation.controller.admin.response.AdminStoreListResponse;
import com.example.accommodation.global.error.NotFoundException;
import com.example.accommodation.repository.ReservationRepository;
import com.example.accommodation.repository.StoreRepository;
import com.example.accommodation.repository.model.condition.ReservationSearchCondition;
import com.example.accommodation.repository.model.condition.StoreSearchCondition;
import com.example.accommodation.repository.model.result.AdminReservationResult;
import com.example.accommodation.repository.model.result.AdminStoreResult;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final StoreRepository storeRepository;
    private final ReservationRepository reservationRepository;

    /**
     * <h4> 관리자 숙소 목록을 조회한다 </h4>
     * @param request {@link AdminStoreListRequest}
     * @return {@link AdminStoreListResponse}
     */
    public AdminStoreListResponse findStores(AdminStoreListRequest request) {
        StoreSearchCondition condition = StoreSearchCondition.fromAdmin(request);

        // 관리자 숙소 목록을 size + 1 건 조회한다.
        List<AdminStoreResult> stores = storeRepository.findAdminStores(condition);

        // 다음 페이지 존재 여부를 계산한다.
        boolean hasNext = stores.size() > condition.size();

        // 응답에 포함할 목록을 잘라낸다.
        List<AdminStoreResult> pagedStores =
            hasNext ? stores.subList(0, condition.size()) : stores;

        // 응답을 조립한다.
        return AdminStoreListResponse.from(pagedStores, condition.page(), condition.size(), hasNext);
    }

    /**
     * <h4> 관리자 숙소 상세를 조회한다 </h4>
     * @param request {@link AdminStoreDetailRequest}
     * @return {@link AdminStoreDetailResponse}
     */
    public AdminStoreDetailResponse findStore(AdminStoreDetailRequest request) {
        // 숙소를 조회한다.
        AdminStoreResult store = storeRepository.findAdminStoreById(request.storeId())
                .orElseThrow(() -> new NotFoundException(
                        "숙소를 찾을 수 없습니다.",
                        new IllegalArgumentException("storeId=" + request.storeId())
                ));

        // 응답을 조립한다.
        return AdminStoreDetailResponse.from(store);
    }

    /**
     * <h4> 관리자 예약 목록을 조회한다 </h4>
     * @param request {@link AdminReservationListRequest}
     * @return {@link AdminReservationListResponse}
     */
    public AdminReservationListResponse findReservations(AdminReservationListRequest request) {
        ReservationSearchCondition condition = ReservationSearchCondition.fromAdmin(request);

        // 관리자 예약 목록을 size + 1 건 조회한다.
        List<AdminReservationResult> reservations = reservationRepository.findReservations(condition);

        // 다음 페이지 존재 여부를 계산한다.
        boolean hasNext = reservations.size() > condition.size();

        // 응답에 포함할 목록을 잘라낸다.
        List<AdminReservationResult> pagedReservations = hasNext
                ? reservations.subList(0, condition.size())
                : reservations;

        // 응답을 조립한다.
        return AdminReservationListResponse.from(
                pagedReservations,
                condition.page(),
                condition.size(),
                hasNext
        );
    }

    /**
     * <h4> 관리자 예약 상세를 조회한다 </h4>
     * @param request {@link AdminReservationDetailRequest}
     * @return {@link AdminReservationDetailResponse}
     */
    public AdminReservationDetailResponse findReservation(AdminReservationDetailRequest request) {
        // 예약을 조회한다.
        AdminReservationResult reservation = reservationRepository.findReservationById(request.reservationId())
                .orElseThrow(() -> new NotFoundException(
                        "예약을 찾을 수 없습니다.",
                        new IllegalArgumentException("reservationId=" + request.reservationId())
                ));

        // 응답을 조립한다.
        return AdminReservationDetailResponse.from(reservation);
    }
}
