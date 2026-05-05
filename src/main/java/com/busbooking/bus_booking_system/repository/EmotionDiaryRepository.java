package com.busbooking.bus_booking_system.repository;

import com.busbooking.bus_booking_system.entity.EmotionDiary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 情绪日记Repository
 */
@Repository
public interface EmotionDiaryRepository extends JpaRepository<EmotionDiary, Long> {

    /**
     * 根据用户ID分页查找日记
     */
    Page<EmotionDiary> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * 根据用户ID和日期范围查找日记
     */
    List<EmotionDiary> findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(
        Long userId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查找用户某个月的日记
     */
    long countByUserIdAndCreatedAtBetween(Long userId, LocalDateTime startTime, LocalDateTime endTime);

    long countByUserId(Long userId);
}
