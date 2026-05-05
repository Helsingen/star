package com.busbooking.bus_booking_system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 用户主实体 - 星座情绪陪伴APP
 */
@Entity
@Table(name = "m_user", indexes = {
    @Index(name = "idx_mobile", columnList = "mobile"),
    @Index(name = "idx_uid", columnList = "uid"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户唯一ID */
    @Column(unique = true, nullable = false)
    private String uid;

    /** 手机号（主号） */
    @Column(unique = true, nullable = false)
    private String mobile;

    /** 昵称 */
    @Column(length = 64)
    private String nickname;

    /** 头像URL */
    @Column(length = 255)
    private String avatarUrl;

    /** 性别: 0-保密, 1-男, 2-女 */
    private Integer gender;

    /** 出生日期 */
    private String birthDate;

    /** 星座 */
    @Column(length = 20)
    private String constellation;

    /** 个人简介 */
    @Column(columnDefinition = "TEXT")
    private String bio;

    /** 账号状态: 0-禁用, 1-正常 */
    private Integer status = 1;

    /** 乐观锁版本号 */
    @Version
    private Integer version = 0;

    /** 虚拟星光值（虚拟货币） */
    private Integer starlight = 0;

    /** 创建时间 */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 删除时间（软删除） */
    private LocalDateTime deletedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = 1;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getUsername() {
        return this.mobile;
    }

    @Override
    public String getPassword() {
        // 使用mobile作为标识，实际密码由认证表管理
        return this.mobile;
    }

    @Override
    public boolean isAccountNonExpired() {
        return this.status == 1;
    }

    @Override
    public boolean isAccountNonLocked() {
        return this.status == 1;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return this.status == 1;
    }
}
