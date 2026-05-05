package com.busbooking.bus_booking_system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 登录日志表 - 仅插入，不更新
 */
@Entity
@Table(name = "t_login_log", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户ID */
    @Column(nullable = false)
    private Long userId;

    /** 登录IP */
    @Column(length = 50)
    private String ipAddress;

    /** 浏览器/客户端信息 */
    @Column(length = 500)
    private String userAgent;

    /** 登录方式: web, mobile_app, wechat等 */
    @Column(length = 32)
    private String loginType;

    /** 登录状态: 1-成功, 0-失败 */
    @Column(nullable = false)
    private Integer loginStatus = 1;

    /** 失败原因 */
    @Column(length = 255)
    private String failureReason;

    /** 创建时间 */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
