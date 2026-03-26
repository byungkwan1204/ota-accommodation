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
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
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
        name = "inventories",
        indexes = {
                @Index(
                        name = "idx_inventories_rate_plan_id_sale_date",
                        columnList = "rate_plan_id, sale_date"
                )
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_inventories_rate_plan_id_sale_date",
                        columnNames = {"rate_plan_id", "sale_date"}
                )
        }
)
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rate_plan_id", nullable = false)
    private RatePlan ratePlan;

    @Column(nullable = false)
    private LocalDate saleDate;

    @Column(nullable = false)
    private LocalDateTime checkIn;

    @Column(nullable = false)
    private LocalDateTime checkOut;

    @Column(nullable = false)
    private Integer sellPrice;

    @Column(nullable = false)
    private Integer totalCount;

    @Column(nullable = false)
    private Integer soldCount;

    @Column(nullable = false)
    private Integer remainCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InventoryStatus status;

    @Column(nullable = false)
    private boolean isSellable;

    @Column
    private Integer useTime;

    @CreatedDate
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    private Inventory(
        Long id,
        RatePlan ratePlan,
        LocalDate saleDate, LocalDateTime checkIn, LocalDateTime checkOut,
        Integer sellPrice,
        Integer totalCount,
        Integer soldCount,
        Integer remainCount,
        InventoryStatus status,
        boolean isSellable, Integer useTime,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        this.id = id;
        this.ratePlan = ratePlan;
        this.saleDate = saleDate;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.sellPrice = sellPrice;
        this.totalCount = totalCount;
        this.soldCount = soldCount;
        this.remainCount = remainCount;
        this.status = status;
        this.isSellable = isSellable;
        this.useTime = useTime;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Inventory create(
            RatePlan ratePlan,
            LocalDate saleDate,
            LocalDateTime checkIn,
            LocalDateTime checkOut,
            Integer sellPrice,
            Integer totalCount,
            boolean isSellable,
            Integer useTime
    ) {
        return Inventory.builder()
                .ratePlan(ratePlan)
                .saleDate(saleDate)
                .checkIn(checkIn)
                .checkOut(checkOut)
                .sellPrice(sellPrice)
                .totalCount(totalCount)
                .soldCount(0)
                .remainCount(totalCount)
                .status(InventoryStatus.STABLE)
                .isSellable(isSellable)
                .useTime(useTime)
                .build();
    }

    public void sync(
            LocalDateTime checkIn,
            LocalDateTime checkOut,
            Integer sellPrice,
            Integer totalCount,
            boolean isSellable,
            Integer useTime
    ) {
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.sellPrice = sellPrice;
        this.totalCount = totalCount;
        this.remainCount = Math.max(totalCount - this.soldCount, 0);
        this.status = InventoryStatus.STABLE;
        this.isSellable = isSellable;
        this.useTime = useTime;
    }
}
