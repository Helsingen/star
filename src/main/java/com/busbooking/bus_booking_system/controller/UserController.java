package com.busbooking.bus_booking_system.controller;

import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 用户控制器 - 用户信息管理
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/{userId}")
    public ResponseEntity<?> getUser(@PathVariable Long userId) {
        try {
            logger.info("Fetching user info for userId: {}", userId);
            User user = userService.getUser(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("data", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching user info", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 获取用户个人资料
     */
    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getUserProfile(@PathVariable Long userId) {
        try {
            logger.info("Fetching user profile for userId: {}", userId);
            User user = userService.getUser(userId);

            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getId());
            data.put("uid", user.getUid());
            data.put("mobile", user.getMobile());
            data.put("nickname", user.getNickname());
            data.put("avatarUrl", user.getAvatarUrl());
            data.put("gender", user.getGender());
            data.put("birthDate", user.getBirthDate());
            data.put("constellation", user.getConstellation());
            data.put("bio", user.getBio());
            data.put("starlight", user.getStarlight());
            data.put("status", user.getStatus());
            data.put("createdAt", user.getCreatedAt());

            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching user profile", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable Long userId,
                                        @RequestBody UpdateUserRequest request) {
        try {
            logger.info("Updating user info for userId: {}", userId);

            User updatedUser = userService.updateUser(
                    userId,
                    request.getNickname(),
                    request.getGender(),
                    request.getBirthDate(),
                    request.getConstellation()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "用户信息更新成功");
            response.put("data", updatedUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error updating user info", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 更新用户头像
     */
    @PutMapping("/{userId}/avatar")
    public ResponseEntity<?> updateAvatar(@PathVariable Long userId,
                                          @RequestBody AvatarUpdateRequest request) {
        try {
            logger.info("Updating avatar for userId: {}", userId);

            User user = userService.getUser(userId);
            user.setAvatarUrl(request.getAvatarUrl());

            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "头像更新成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error updating avatar", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 查询用户是否存在
     */
    @GetMapping("/check/{mobile}")
    public ResponseEntity<?> checkUserExists(@PathVariable String mobile) {
        try {
            logger.info("Checking if user exists with mobile: {}", mobile);

            Optional<User> userOpt = userService.getUserByMobile(mobile);

            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("exists", userOpt.isPresent());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error checking user existence", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }
}

/**
 * 用户更新请求DTO
 */
class UpdateUserRequest {
    private String nickname;
    private Integer gender;
    private String birthDate;
    private String constellation;

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }

    public String getBirthDate() { return birthDate; }
    public void setBirthDate(String birthDate) { this.birthDate = birthDate; }

    public String getConstellation() { return constellation; }
    public void setConstellation(String constellation) { this.constellation = constellation; }
}

/**
 * 头像更新请求DTO
 */
class AvatarUpdateRequest {
    private String avatarUrl;

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
}

