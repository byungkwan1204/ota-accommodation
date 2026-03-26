package com.example.accommodation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Getter
@Entity
@Table(
        name = "reservations",
        indexes = {
                @Index(
                        name = "idx_reservations_status_expires_at",
                        columnList = "status, expires_at"
                )
        }
)
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String reservationNumber;

    @Column(nullable = false)
    private Long ratePlanId;

    @Column(nullable = false)
    private LocalDate checkIn;

    @Column(nullable = false)
    private LocalDate checkOut;

    @Column(nullable = false)
    private Integer guestCount;

    @Column(nullable = false, length = 100)
    private String reserverName;

    @Column(nullable = false, length = 30)
    private String reserverPhone;

    @Column(nullable = false)
    private Integer totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StoreType storeType;

    @Column(length = 100)
    private String externalStoreId;

    @Column(length = 100)
    private String externalReservationId;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @CreatedDate
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    private Reservation(
            Long id,
            String reservationNumber,
            Long ratePlanId,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer guestCount,
            String reserverName,
            String reserverPhone,
            Integer totalPrice,
            StoreType storeType,
            String externalStoreId,
            String externalReservationId,
            LocalDateTime expiresAt,
            ReservationStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.reservationNumber = reservationNumber;
        this.ratePlanId = ratePlanId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guestCount = guestCount;
        this.reserverName = reserverName;
        this.reserverPhone = reserverPhone;
        this.totalPrice = totalPrice;
        this.storeType = storeType;
        this.externalStoreId = externalStoreId;
        this.externalReservationId = externalReservationId;
        this.expiresAt = expiresAt;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Reservation create(
            Long ratePlanId,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer guestCount,
            String reserverName,
            String reserverPhone,
            Integer totalPrice,
            StoreType storeType,
            String externalStoreId,
            LocalDateTime expiresAt
    ) {
        return Reservation.builder()
                .reservationNumber("RSV-" + UUID.randomUUID())
                .ratePlanId(ratePlanId)
                .checkIn(checkIn)
                .checkOut(checkOut)
                .guestCount(guestCount)
                .reserverName(reserverName)
                .reserverPhone(reserverPhone)
                .totalPrice(totalPrice)
                .storeType(storeType)
                .externalStoreId(externalStoreId)
                .expiresAt(expiresAt)
                .status(ReservationStatus.PREPARED)
                .build();
    }

    public void assignExternalReservationId(String externalReservationId) {
        this.externalReservationId = externalReservationId;
    }

    public void confirm() {
        this.status = ReservationStatus.CONFIRMED;
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELED;
    }

    public boolean isExpired(LocalDateTime now) {
        return !this.expiresAt.isAfter(now);
    }

    public boolean isExternalStoreReservation() {
        return this.storeType == StoreType.EXTERNAL;
    }
}
