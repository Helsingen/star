package com.busbooking.bus_booking_system.service;

import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * 用户服务 - 处理用户相关的业务逻辑
 */
@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 根据手机号查询用户
     */
    public Optional<User> getUserByMobile(String mobile) {
        logger.debug("Fetching user by mobile: {}", mobile);
        return userRepository.findByMobile(mobile);
    }

    /**
     * 根据uid查询用户
     */
    public Optional<User> getUserByUid(String uid) {
        logger.debug("Fetching user by uid: {}", uid);
        return userRepository.findByUid(uid);
    }

    /**
     * 根据手机号查询用户（不存在则抛异常）
     */
    public User getUserByMobileRequired(String mobile) {
        return getUserByMobile(mobile).orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    /**
     * 创建新用户
     */
    public User createUser(String mobile, String nickname, String constellation) {
        logger.info("Creating new user with mobile: {}", mobile);

        // 检查手机号是否已存在
        if (userRepository.existsByMobile(mobile)) {
            throw new RuntimeException("手机号已被注册");
        }

        User user = User.builder()
                .uid(UUID.randomUUID().toString())
                .mobile(mobile)
                .nickname(nickname)
                .constellation(constellation)
                .gender(0) // 默认保密
                .status(1) // 启用
                .starlight(0) // 初始星光值
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);
        logger.info("User created successfully with uid: {}", savedUser.getUid());
        return savedUser;
    }

    /**
     * 更新用户信息
     */
    public User updateUser(Long userId, String nickname, Integer gender, String birthDate, String constellation) {
        logger.info("Updating user with id: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (nickname != null) {
            user.setNickname(nickname);
        }
        if (gender != null) {
            user.setGender(gender);
        }
        if (birthDate != null) {
            user.setBirthDate(birthDate);
        }
        if (constellation != null) {
            user.setConstellation(constellation);
        }
        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);
        logger.info("User updated successfully with id: {}", userId);
        return updatedUser;
    }

    /**
     * 更新完整用户资料（我的页面）
     */
    public User updateProfile(Long userId,
                              String nickname,
                              Integer gender,
                              String birthDate,
                              String constellation,
                              String bio,
                              String avatarUrl) {
        User user = getUser(userId);
        if (nickname != null) {
            user.setNickname(nickname);
        }
        if (gender != null) {
            user.setGender(gender);
        }
        if (birthDate != null) {
            user.setBirthDate(birthDate);
        }
        if (constellation != null) {
            user.setConstellation(constellation);
        }
        if (bio != null) {
            user.setBio(bio);
        }
        if (avatarUrl != null) {
            user.setAvatarUrl(avatarUrl);
        }
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    /**
     * 获取用户信息
     */
    public User getUser(Long userId) {
        logger.debug("Fetching user with id: {}", userId);
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    /**
     * 增加用户星光值
     */
    public User addStarlight(Long userId, Integer amount) {
        logger.info("Adding {} starlight to user: {}", amount, userId);

        User user = getUser(userId);
        user.setStarlight(user.getStarlight() + amount);
        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);
        logger.info("Starlight added successfully for user: {}", userId);
        return updatedUser;
    }

    /**
     * 消费用户星光值
     */
    public User deductStarlight(Long userId, Integer amount) {
        logger.info("Deducting {} starlight from user: {}", amount, userId);

        User user = getUser(userId);
        if (user.getStarlight() < amount) {
            throw new RuntimeException("星光值不足");
        }
        user.setStarlight(user.getStarlight() - amount);
        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);
        logger.info("Starlight deducted successfully for user: {}", userId);
        return updatedUser;
    }
}
