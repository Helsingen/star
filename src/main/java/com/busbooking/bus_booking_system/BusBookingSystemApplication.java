package com.busbooking.bus_booking_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * 星座情绪陪伴APP - 后端主应用程序
 *
 * 核心功能:
 * - 用户认证与管理
 * - 虚拟玩具养成系统
 * - 情绪日记记录
 * - 星座信息展示
 * - 硬件蓝牙交互
 */
@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.busbooking.bus_booking_system.repository")
@EntityScan(basePackages = "com.busbooking.bus_booking_system.entity")
public class BusBookingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(BusBookingSystemApplication.class, args);
    }
}
