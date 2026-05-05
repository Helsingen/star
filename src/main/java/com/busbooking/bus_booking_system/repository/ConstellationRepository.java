package com.busbooking.bus_booking_system.repository;

import com.busbooking.bus_booking_system.entity.Constellation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 星座信息Repository
 */
@Repository
public interface ConstellationRepository extends JpaRepository<Constellation, Long> {

    /**
     * 根据星座名称查找
     */
    Optional<Constellation> findByConstellationName(String constellationName);
}
