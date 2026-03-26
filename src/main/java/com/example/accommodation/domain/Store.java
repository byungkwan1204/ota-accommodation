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
import jakarta.persistence.UniqueConstraint;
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
        name = "stores",
        indexes = {
                @Index(
                        name = "idx_stores_top_region_name_id",
                        columnList = "top_region_name, id"
                )
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_stores_external_id",
                        columnNames = {"external_id"}
                )
        }
)
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "external_id", unique = true, length = 100)
    private String externalId;

    @Column(length = 500)
    private String thumbnail;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, length = 100)
    private String topRegionName;

    @Column(nullable = false, length = 100)
    private String subRegionName;

    @Column(nullable = false, length = 500)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StoreStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StoreType storeType;

    @CreatedDate
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    private Store(
            Long id,
            String name,
            String externalId,
            String thumbnail,
            String description,
            String topRegionName,
            String subRegionName,
            String address,
            StoreStatus status,
            StoreType storeType,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.name = name;
        this.externalId = externalId;
        this.thumbnail = thumbnail;
        this.description = description;
        this.topRegionName = topRegionName;
        this.subRegionName = subRegionName;
        this.address = address;
        this.status = status;
        this.storeType = storeType;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Store create(
            String name,
            String thumbnail,
            String description,
            String topRegionName,
            String subRegionName,
            String address
    ) {
        return Store.builder()
                .name(name)
                .externalId(null)
                .thumbnail(thumbnail)
                .description(description)
                .topRegionName(topRegionName)
                .subRegionName(subRegionName)
                .address(address)
                .status(StoreStatus.STABLE)
                .storeType(StoreType.INTERNAL)
                .build();
    }

    public static Store createExternal(
            String externalId,
            String name,
            String thumbnail,
            String description,
            String topRegionName,
            String subRegionName,
            String address
    ) {
        return Store.builder()
                .name(name)
                .externalId(externalId)
                .thumbnail(thumbnail)
                .description(description)
                .topRegionName(topRegionName)
                .subRegionName(subRegionName)
                .address(address)
                .status(StoreStatus.STABLE)
                .storeType(StoreType.EXTERNAL)
                .build();
    }

    public void syncExternal(
            String name,
            String thumbnail,
            String description,
            String topRegionName,
            String subRegionName,
            String address
    ) {
        this.name = name;
        this.thumbnail = thumbnail;
        this.description = description;
        this.topRegionName = topRegionName;
        this.subRegionName = subRegionName;
        this.address = address;
        this.status = StoreStatus.STABLE;
        this.storeType = StoreType.EXTERNAL;
    }
}
