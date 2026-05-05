package com.busbooking.bus_booking_system.repository;

import com.busbooking.bus_booking_system.entity.DailyCheckIn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyCheckInRepository extends JpaRepository<DailyCheckIn, Long> {

    Optional<DailyCheckIn> findByUserIdAndCheckInDate(Long userId, LocalDate checkInDate);

    long countByUserId(Long userId);

    List<DailyCheckIn> findByUserIdAndCheckInDateBetweenOrderByCheckInDateAsc(Long userId, LocalDate start, LocalDate end);
}

