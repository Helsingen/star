package com.busbooking.bus_booking_system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日签到记录，依赖服务端日期防止篡改本地时间重复签到。
 */
@Entity
@Table(name = "t_daily_check_in", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_check_in_date", columnNames = {"user_id", "check_in_date"})
}, indexes = {
        @Index(name = "idx_user_check_in", columnList = "user_id,check_in_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyCheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private LocalDate checkInDate;

    @Column(nullable = false)
    private Integer streakDays;

    @Column(nullable = false)
    private Integer starlightReward;

    @Column(nullable = false)
    private Integer growthReward;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}

