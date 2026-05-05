package com.busbooking.bus_booking_system.repository;

import com.busbooking.bus_booking_system.entity.UserAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户认证Repository
 */
@Repository
public interface UserAuthRepository extends JpaRepository<UserAuth, Long> {

    /**
     * 根据认证方式和认证标识查找
     */
    Optional<UserAuth> findByAuthTypeAndAuthKey(String authType, String authKey);

    /**
     * 根据用户ID和认证方式查找
     */
    Optional<UserAuth> findByUserIdAndAuthType(Long userId, String authType);

    /**
     * 检查认证标识是否存在
     */
    boolean existsByAuthTypeAndAuthKey(String authType, String authKey);
}
