package com.example.accommodation.service.mobile;

import com.example.accommodation.controller.mobile.request.MobileReservationCancelRequest;
import com.example.accommodation.controller.mobile.request.MobileReservationConfirmRequest;
import com.example.accommodation.controller.mobile.request.MobileReservationCreateRequest;
import com.example.accommodation.controller.mobile.response.MobileReservationCancelResponse;
import com.example.accommodation.controller.mobile.response.MobileReservationConfirmResponse;
import com.example.accommodation.controller.mobile.response.MobileReservationCreateResponse;
import com.example.accommodation.domain.RatePlan;
import com.example.accommodation.domain.Reservation;
import com.example.accommodation.global.error.BadRequestException;
import com.example.accommodation.global.error.NotFoundException;
import com.example.accommodation.repository.InventoryRepository;
import com.example.accommodation.repository.RatePlanCommandRepository;
import com.example.accommodation.repository.ReservationCommandRepository;
import com.example.accommodation.service.mobile.processor.ExternalReservationProcessor;
import com.example.accommodation.service.mobile.processor.InventoryReservationProcessor;
import com.example.accommodation.service.mobile.processor.ReservationExpirationProcessor;
import com.example.accommodation.service.mobile.validator.MobileReservationValidator;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MobileReservationService {

    private final RatePlanCommandRepository ratePlanCommandRepository;
    private final InventoryRepository inventoryRepository;
    private final ReservationCommandRepository reservationCommandRepository;
    private final MobileReservationValidator mobileReservationValidator;
    private final InventoryReservationProcessor inventoryReservationProcessor;
    private final ExternalReservationProcessor externalReservationProcessor;
    private final ReservationExpirationProcessor reservationExpirationProcessor;

    /**
     * <h4> 모바일 예약을 생성한다 </h4>
     * @param request {@link MobileReservationCreateRequest}
     * @return {@link MobileReservationCreateResponse}
     */
    @Transactional
    public MobileReservationCreateResponse createReservation(MobileReservationCreateRequest request) {
        // 1단계로 예약 생성 요청을 검증한다.
        mobileReservationValidator.validateCreate(request);

        // 2단계로 요금제를 조회한다.
        RatePlan ratePlan = ratePlanCommandRepository.findStableById(request.ratePlanId())
                .orElseThrow(() -> new NotFoundException(
                        "요금 정책을 찾을 수 없습니다.",
                        new IllegalArgumentException("ratePlanId=" + request.ratePlanId())
                ));

        // 3단계로 예약 총 판매 금액을 조회한다.
        Integer totalPrice = inventoryRepository.findRatePlanTotalPrice(
                        ratePlan.getId(),
                        request.checkIn(),
                        request.checkOut()
                )
                .orElseThrow(() -> new BadRequestException(
                        "예약 가능한 재고가 없습니다.",
                        new IllegalStateException(
                                "ratePlanId=" + ratePlan.getId()
                                        + ", checkIn=" + request.checkIn()
                                        + ", checkOut=" + request.checkOut()
                        )
                ));

        // 4단계로 재고를 차감한다.
        inventoryReservationProcessor.decreaseInventories(ratePlan.getId(), request.checkIn(), request.checkOut());

        // 5단계로 가예약 엔티티를 생성한다.
        Reservation reservation = Reservation.create(
                ratePlan.getId(),
                request.checkIn(),
                request.checkOut(),
                request.guestCount(),
                request.reserverName(),
                request.reserverPhone(),
                totalPrice,
                ratePlan.getRoom().getStore().getStoreType(),
                ratePlan.getRoom().getStore().getExternalId(),
                LocalDateTime.now().plusMinutes(10)
        );

        // 6단계로 예약을 저장한다.
        Reservation savedReservation = reservationCommandRepository.save(reservation);

        // 7단계로 외부 숙소면 외부 OTA 예약을 생성한다.
        String externalReservationId = externalReservationProcessor.createReservation(savedReservation);

        if (externalReservationId != null) {
            savedReservation.assignExternalReservationId(externalReservationId);
            savedReservation = reservationCommandRepository.save(savedReservation);
        }

        // 8단계로 응답을 조립한다.
        return MobileReservationCreateResponse.from(savedReservation);
    }

    /**
     * <h4> 모바일 예약을 확정한다 </h4>
     * @param request {@link MobileReservationConfirmRequest}
     * @return {@link MobileReservationConfirmResponse}
     */
    @Transactional
    public MobileReservationConfirmResponse confirmReservation(MobileReservationConfirmRequest request) {
        // 1단계로 예약을 조회한다.
        Reservation reservation = reservationCommandRepository.findById(request.reservationId())
                .orElseThrow(() -> new NotFoundException(
                        "예약을 찾을 수 없습니다.",
                        new IllegalArgumentException("reservationId=" + request.reservationId())
                ));

        // 2단계로 예약 확정 가능 상태인지 검증한다.
        mobileReservationValidator.validateConfirmable(reservation);

        // 3단계로 예약 상태를 확정으로 변경한다.
        reservation.confirm();

        // 4단계로 예약을 저장한다.
        Reservation savedReservation = reservationCommandRepository.save(reservation);

        // 5단계로 응답을 조립한다.
        return MobileReservationConfirmResponse.from(savedReservation);
    }

    /**
     * <h4> 모바일 예약을 취소한다 </h4>
     * @param reservationId 예약 ID
     * @param request {@link MobileReservationCancelRequest}
     * @return {@link MobileReservationCancelResponse}
     */
    @Transactional
    public MobileReservationCancelResponse cancelReservation(Long reservationId, MobileReservationCancelRequest request) {
        // 1단계로 예약을 조회한다.
        Reservation reservation = reservationCommandRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException(
                        "예약을 찾을 수 없습니다.",
                        new IllegalArgumentException("reservationId=" + reservationId)
                ));

        // 2단계로 예약 취소 가능 상태인지 검증한다.
        mobileReservationValidator.validateCancelable(reservation);

        // 3단계로 재고를 복구한다.
        inventoryReservationProcessor.restoreInventories(
                reservation.getRatePlanId(),
                reservation.getCheckIn(),
                reservation.getCheckOut()
        );

        // 4단계로 외부 OTA 예약이 존재하면 취소 요청을 전달한다.
        externalReservationProcessor.cancelReservation(reservation);

        // 5단계로 예약 상태를 취소로 변경한다.
        reservation.cancel();

        // 6단계로 예약을 저장한다.
        Reservation savedReservation = reservationCommandRepository.save(reservation);

        // 7단계로 응답을 조립한다.
        return MobileReservationCancelResponse.from(savedReservation);
    }

    /**
     * <h4> 만료된 가예약을 정리한다 </h4>
     */
    public void expirePreparedReservations() {
        // 만료된 가예약 ID 목록을 조회한다.
        reservationCommandRepository.findExpiredPreparedReservationIds(LocalDateTime.now())
                .forEach(reservationExpirationProcessor::expireReservation);
    }
}
