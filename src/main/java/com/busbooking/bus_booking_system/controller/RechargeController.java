package com.busbooking.bus_booking_system.controller;

import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.security.CurrentUserProvider;
import com.busbooking.bus_booking_system.service.RechargeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/recharge")
public class RechargeController {

    private final CurrentUserProvider currentUserProvider;
    private final RechargeService rechargeService;

    public RechargeController(CurrentUserProvider currentUserProvider, RechargeService rechargeService) {
        this.currentUserProvider = currentUserProvider;
        this.rechargeService = rechargeService;
    }

    @PostMapping("/topup")
    public ResponseEntity<?> topup(@RequestBody TopupRequest request) {
        try {
            User user = currentUserProvider.getCurrentUser();
            RechargeService.RechargeResult result = rechargeService.recharge(user, request.amountYuan);
            return ResponseEntity.ok(Map.of("code", 200, "message", "充值成功", "data", result));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", e.getMessage()));
        }
    }

    @GetMapping("/records")
    public ResponseEntity<?> records() {
        User user = currentUserProvider.getCurrentUser();
        return ResponseEntity.ok(Map.of("code", 200, "data", rechargeService.recentRecords(user.getId())));
    }

    public static class TopupRequest {
        public int amountYuan;
    }
}
