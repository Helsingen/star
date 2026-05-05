package com.busbooking.bus_booking_system.repository;

import com.busbooking.bus_booking_system.entity.UserPet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户虚拟玩具Repository
 */
@Repository
public interface UserPetRepository extends JpaRepository<UserPet, Long> {

    /**
     * 根据用户ID查找玩具
     */
    Optional<UserPet> findByUserId(Long userId);

    /**
     * 检查用户是否有玩具
     */
    boolean existsByUserId(Long userId);
}
