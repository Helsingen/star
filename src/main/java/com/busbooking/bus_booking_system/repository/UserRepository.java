package com.busbooking.bus_booking_system.repository;

import com.busbooking.bus_booking_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户Repository
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据手机号查找用户
     */
    Optional<User> findByMobile(String mobile);

    /**
     * 根据uid查找用户
     */
    Optional<User> findByUid(String uid);

    /**
     * 检查手机号是否存在
     */
    boolean existsByMobile(String mobile);
}