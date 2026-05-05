package com.busbooking.bus_booking_system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 星光值流水：用于签到、日记奖励、充值等来源追踪。
 */
@Entity
@Table(name = "t_starlight_txn", indexes = {
        @Index(name = "idx_txn_user_created", columnList = "user_id,created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StarlightTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Integer changeAmount;

    @Column(nullable = false)
    private Integer balanceAfter;

    @Column(nullable = false, length = 32)
    private String bizType;

    @Column(length = 64)
    private String bizRef;

    @Column(length = 255)
    private String remark;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}

