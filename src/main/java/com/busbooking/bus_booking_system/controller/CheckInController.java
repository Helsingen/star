package com.busbooking.bus_booking_system.controller;

import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.security.CurrentUserProvider;
import com.busbooking.bus_booking_system.service.CheckInService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/check-ins")
public class CheckInController {

    private final CurrentUserProvider currentUserProvider;
    private final CheckInService checkInService;

    public CheckInController(CurrentUserProvider currentUserProvider, CheckInService checkInService) {
        this.currentUserProvider = currentUserProvider;
        this.checkInService = checkInService;
    }

    @GetMapping("/today")
    public ResponseEntity<?> todayStatus() {
        User user = currentUserProvider.getCurrentUser();
        CheckInService.TodayCheckInStatus status = checkInService.getTodayStatus(user.getId());
        return ResponseEntity.ok(Map.of("code", 200, "data", status));
    }

    @PostMapping
    public ResponseEntity<?> doCheckIn() {
        try {
            User user = currentUserProvider.getCurrentUser();
            CheckInService.CheckInResult result = checkInService.checkInToday(user);
            return ResponseEntity.ok(Map.of("code", 200, "message", "签到成功", "data", result));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", e.getMessage()));
        }
    }

    @GetMapping("/calendar")
    public ResponseEntity<?> calendar(@RequestParam(required = false) String month) {
        User user = currentUserProvider.getCurrentUser();
        YearMonth yearMonth = (month == null || month.isBlank()) ? YearMonth.now() : YearMonth.parse(month);

        Map<String, Object> data = new HashMap<>();
        data.put("month", yearMonth.toString());
        data.put("dates", checkInService.monthCheckInDates(user.getId(), yearMonth));

        return ResponseEntity.ok(Map.of("code", 200, "data", data));
    }
}

