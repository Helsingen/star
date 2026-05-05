package com.busbooking.bus_booking_system.repository;

import com.busbooking.bus_booking_system.entity.SmsCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 短信验证码Repository
 */
@Repository
public interface SmsCodeRepository extends JpaRepository<SmsCode, Long> {

    /**
     * 查找未使用的、未过期的验证码
     */
    @Query("SELECT sc FROM SmsCode sc WHERE sc.mobile = :mobile " +
           "AND sc.codeType = :codeType AND sc.isUsed = false " +
           "AND sc.expireTime > :now ORDER BY sc.id DESC LIMIT 1")
    Optional<SmsCode> findValidCode(@Param("mobile") String mobile,
                                    @Param("codeType") String codeType,
                                    @Param("now") LocalDateTime now);

    /**
     * 查找指定验证码
     */
    Optional<SmsCode> findByMobileAndCodeAndCodeType(String mobile, String code, String codeType);

    /**
     * 查询最近的验证码
     */
    @Query("SELECT sc FROM SmsCode sc WHERE sc.mobile = :mobile " +
           "AND sc.codeType = :codeType ORDER BY sc.id DESC LIMIT 1")
    Optional<SmsCode> findLatestCode(@Param("mobile") String mobile,
                                     @Param("codeType") String codeType);
}
