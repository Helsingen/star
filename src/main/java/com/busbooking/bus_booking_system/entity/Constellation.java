package com.busbooking.bus_booking_system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 星座信息表 - 12星座数据
 */
@Entity
@Table(name = "t_constellation", indexes = {
    @Index(name = "idx_constellation_name", columnList = "constellation_name")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Constellation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 星座名称 */
    @Column(unique = true, nullable = false, length = 20)
    private String constellationName;

    /** 星座图标URL */
    @Column(length = 255)
    private String iconUrl;

    /** 星座描述 */
    @Column(columnDefinition = "TEXT")
    private String description;

    /** 日期范围 */
    @Column(length = 50)
    private String dateRange;

    /** 特性描述 */
    @Column(columnDefinition = "TEXT")
    private String characteristics;

    /** 创建时间 */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
