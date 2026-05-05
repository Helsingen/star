package com.busbooking.bus_booking_system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户虚拟玩具表 - 星座养成系统
 */
@Entity
@Table(name = "t_user_pet", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户ID */
    @Column(nullable = false)
    private Long userId;

    /** 玩具名称 */
    @Column(nullable = false, length = 64)
    private String petName;

    /** 玩具类型（对应星座） */
    @Column(nullable = false, length = 32)
    private String petType;

    /** 成长阶段: 1-幼年, 2-青年, 3-完全体 */
    @Column(nullable = false)
    private Integer level = 1;

    /** 经验值 */
    @Column(nullable = false)
    private Integer experience = 0;

    /** 心情值(0-100) */
    @Column(nullable = false)
    private Integer moodValue = 100;

    /** 能量值(0-100) */
    @Column(nullable = false)
    private Integer energyValue = 100;

    /** 上次喂食时间 */
    private LocalDateTime lastFedAt;

    /** 上次抚摸时间 */
    private LocalDateTime lastStrokedAt;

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
