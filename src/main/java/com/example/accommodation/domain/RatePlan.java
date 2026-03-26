package com.example.accommodation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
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
        name = "rate_plans",
        indexes = {
                @Index(
                        name = "idx_rate_plans_room_id_sale_type",
                        columnList = "room_id, sale_type"
                )
        }
)
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RatePlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SaleType saleType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RatePlanStatus status;

    @Column(nullable = false)
    private boolean isSellable;

    @CreatedDate
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    private RatePlan(
            Long id,
            Room room,
            SaleType saleType,
            RatePlanStatus status,
            boolean isSellable,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.room = room;
        this.saleType = saleType;
        this.status = status;
        this.isSellable = isSellable;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static RatePlan create(
            Room room,
            SaleType saleType,
            boolean isSellable
    ) {
        return RatePlan.builder()
                .room(room)
                .saleType(saleType)
                .status(RatePlanStatus.STABLE)
                .isSellable(isSellable)
                .build();
    }

    public void sync(boolean isSellable) {
        this.status = RatePlanStatus.STABLE;
        this.isSellable = isSellable;
    }
}
