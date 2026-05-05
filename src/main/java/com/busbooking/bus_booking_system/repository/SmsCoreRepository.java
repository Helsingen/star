package com.busbooking.bus_booking_system.repository;

import com.busbooking.bus_booking_system.entity.SmsCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 短信验证码Repository
 */
@Repository
public interface SmsCoreRepository extends JpaRepository<SmsCode, Long> {

    /**
     * 根据手机号和验证码类型查找未使用的最新验证码
     */
    Optional<SmsCode> findFirstByMobileAndCodeTypeAndIsUsedFalseAndExpireTimeAfterOrderByCreatedAtDesc(
        String mobile, String codeType, LocalDateTime now);

    /**
     * 查找某个手机号最新的验证码
     */
    Optional<SmsCode> findFirstByMobileAndCodeTypeOrderByCreatedAtDesc(String mobile, String codeType);
}
