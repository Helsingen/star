package com.busbooking.bus_booking_system.controller;

import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.security.CurrentUserProvider;
import com.busbooking.bus_booking_system.service.ConstellationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/constellations")
public class ConstellationController {

    private final ConstellationService constellationService;
    private final CurrentUserProvider currentUserProvider;

    public ConstellationController(ConstellationService constellationService, CurrentUserProvider currentUserProvider) {
        this.constellationService = constellationService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(Map.of("code", 200, "data", constellationService.getAllConstellations()));
    }

    @GetMapping("/{name}")
    public ResponseEntity<?> detail(@PathVariable String name) {
        try {
            return ResponseEntity.ok(Map.of("code", 200, "data", constellationService.getConstellationByName(name)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", e.getMessage()));
        }
    }

    @GetMapping("/by-date")
    public ResponseEntity<?> byDate(@RequestParam String date) {
        try {
            return ResponseEntity.ok(Map.of("code", 200, "data", constellationService.getConstellationByDate(date)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", e.getMessage()));
        }
    }

    @GetMapping("/fortune/today")
    public ResponseEntity<?> todayFortune(@RequestParam(required = false) String name) {
        String target = name;
        if (target == null || target.isBlank()) {
            User user = currentUserProvider.getCurrentUser();
            target = user.getConstellation();
            if (target == null || target.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("code", 400, "message", "请先设置星座"));
            }
        }

        try {
            return ResponseEntity.ok(Map.of("code", 200, "data", constellationService.getFortune(target)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", e.getMessage()));
        }
    }
}

