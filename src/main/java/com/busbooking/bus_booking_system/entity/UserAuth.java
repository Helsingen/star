package com.busbooking.bus_booking_system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户认证表 - 支持多种登录方式
 */
@Entity
@Table(name = "t_user_auth", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"auth_type", "auth_key"}, name = "uk_auth_type_key")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAuth {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户ID */
    @Column(nullable = false)
    private Long userId;

    /** 认证方式: mobile, email, wechat, qq等 */
    @Column(nullable = false, length = 32)
    private String authType;

    /** 认证标识: 手机号/邮箱/第三方ID等 */
    @Column(nullable = false, length = 128)
    private String authKey;

    /** 密码哈希值（仅用于email类型） */
    @Column(length = 255)
    private String passwordHash;

    /** 是否主认证方式 */
    private Boolean isPrimary = false;

    /** 是否已验证 */
    private Boolean verified = false;

    /** 验证时间 */
    private LocalDateTime verifiedAt;

    /** 乐观锁版本号 */
    @Version
    private Integer version = 0;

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
