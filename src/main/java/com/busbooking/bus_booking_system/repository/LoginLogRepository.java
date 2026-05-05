package com.busbooking.bus_booking_system.repository;

import com.busbooking.bus_booking_system.entity.LoginLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 登录日志Repository - 仅插入，不更新
 */
@Repository
public interface LoginLogRepository extends JpaRepository<LoginLog, Long> {

    /**
     * 查询用户最近的登录记录
     */
    @Query("SELECT ll FROM LoginLog ll WHERE ll.userId = :userId " +
           "ORDER BY ll.createdAt DESC LIMIT :limit")
    List<LoginLog> findRecentLoginsByUser(@Param("userId") Long userId,
                                          @Param("limit") int limit);

    /**
     * 查询指定时间范围内的登录记录
     */
    @Query("SELECT ll FROM LoginLog ll WHERE ll.userId = :userId " +
           "AND ll.createdAt BETWEEN :startTime AND :endTime " +
           "ORDER BY ll.createdAt DESC")
    List<LoginLog> findLoginsByTimeRange(@Param("userId") Long userId,
                                         @Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime);

    /**
     * 统计用户的登录次数
     */
    long countByUserIdAndLoginStatus(@Param("userId") Long userId,
                                     @Param("loginStatus") Integer loginStatus);
}
