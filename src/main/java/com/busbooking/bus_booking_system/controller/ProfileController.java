package com.busbooking.bus_booking_system.controller;

import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.repository.EmotionDiaryRepository;
import com.busbooking.bus_booking_system.security.CurrentUserProvider;
import com.busbooking.bus_booking_system.service.CheckInService;
import com.busbooking.bus_booking_system.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final CurrentUserProvider currentUserProvider;
    private final UserService userService;
    private final CheckInService checkInService;
    private final EmotionDiaryRepository emotionDiaryRepository;

    public ProfileController(CurrentUserProvider currentUserProvider,
                             UserService userService,
                             CheckInService checkInService,
                             EmotionDiaryRepository emotionDiaryRepository) {
        this.currentUserProvider = currentUserProvider;
        this.userService = userService;
        this.checkInService = checkInService;
        this.emotionDiaryRepository = emotionDiaryRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        User user = currentUserProvider.getCurrentUser();
        Map<String, Object> data = Map.of(
                "user", user,
                "stats", Map.of(
                        "totalCheckInDays", checkInService.totalCheckInCount(user.getId()),
                        "totalDiaryCount", emotionDiaryRepository.countByUserId(user.getId())
                )
        );
        return ResponseEntity.ok(Map.of("code", 200, "data", data));
    }

    @PutMapping("/me")
    public ResponseEntity<?> update(@RequestBody UpdateProfileRequest request) {
        User user = currentUserProvider.getCurrentUser();
        User updated = userService.updateProfile(
                user.getId(),
                request.nickname,
                request.gender,
                request.birthDate,
                request.constellation,
                request.bio,
                request.avatarUrl
        );
        return ResponseEntity.ok(Map.of("code", 200, "message", "个人资料更新成功", "data", updated));
    }

    public static class UpdateProfileRequest {
        public String nickname;
        public Integer gender;
        public String birthDate;
        public String constellation;
        public String bio;
        public String avatarUrl;
    }
}
