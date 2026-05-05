package com.busbooking.bus_booking_system.config;

import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 数据初始化器 - 创建默认用户
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // 创建默认管理员用户（如果不存在）
        if (userRepository.findByMobile("13800000000").isEmpty()) {
            User admin = User.builder()
                    .uid(UUID.randomUUID().toString())
                    .mobile("13800000000")
                    .nickname("管理员")
                    .gender(1)
                    .status(1)
                    .starlight(0)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            userRepository.save(admin);
        }
    }
}
