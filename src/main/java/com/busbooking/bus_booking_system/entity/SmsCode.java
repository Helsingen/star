package com.busbooking.bus_booking_system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 短信验证码表 - 不使用乐观锁
 */
@Entity
@Table(name = "t_sms_code", indexes = {
    @Index(name = "idx_mobile_code_type", columnList = "mobile,code_type"),
    @Index(name = "idx_expire_time", columnList = "expire_time")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SmsCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 手机号 */
    @Column(nullable = false, length = 20)
    private String mobile;

    /** 验证码 */
    @Column(nullable = false, length = 10)
    private String code;

    /** 验证码类型: register, login, reset_password等 */
    @Column(nullable = false, length = 32)
    private String codeType;

    /** 是否已使用 */
    @Column(nullable = false)
    private Boolean isUsed = false;

    /** 使用时间 */
    private LocalDateTime usedAt;

    /** 请求IP */
    @Column(length = 50)
    private String ipAddress;

    /** 过期时间 */
    @Column(nullable = false)
    private LocalDateTime expireTime;

    /** 创建时间 */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
