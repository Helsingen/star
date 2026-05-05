package com.busbooking.bus_booking_system.controller;

import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.entity.UserPet;
import com.busbooking.bus_booking_system.security.CurrentUserProvider;
import com.busbooking.bus_booking_system.service.UserPetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pets")
public class PetController {

    private final CurrentUserProvider currentUserProvider;
    private final UserPetService userPetService;

    public PetController(CurrentUserProvider currentUserProvider, UserPetService userPetService) {
        this.currentUserProvider = currentUserProvider;
        this.userPetService = userPetService;
    }

    @PostMapping("/init")
    public ResponseEntity<?> initPet() {
        User user = currentUserProvider.getCurrentUser();
        try {
            UserPet pet = userPetService.getOrCreatePet(user.getId(), user.getConstellation());
            return ResponseEntity.ok(Map.of("code", 200, "message", "玩具初始化成功", "data", pet));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyPet() {
        User user = currentUserProvider.getCurrentUser();
        try {
            return ResponseEntity.ok(Map.of("code", 200, "data", userPetService.getPetStatus(user.getId())));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", e.getMessage()));
        }
    }

    @PostMapping("/feed")
    public ResponseEntity<?> feedPet() {
        User user = currentUserProvider.getCurrentUser();
        try {
            UserPet pet = userPetService.feedPet(user.getId());
            return ResponseEntity.ok(Map.of("code", 200, "message", "喂食成功", "data", pet));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", e.getMessage()));
        }
    }

    @PostMapping("/stroke")
    public ResponseEntity<?> strokePet() {
        User user = currentUserProvider.getCurrentUser();
        try {
            UserPet pet = userPetService.strokePet(user.getId());
            return ResponseEntity.ok(Map.of("code", 200, "message", "互动成功", "data", pet));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", e.getMessage()));
        }
    }

    @PutMapping("/name")
    public ResponseEntity<?> renamePet(@RequestBody RenamePetRequest request) {
        User user = currentUserProvider.getCurrentUser();
        if (request.name == null || request.name.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", "玩具昵称不能为空"));
        }

        UserPet pet = userPetService.renamePet(user.getId(), request.name.trim());
        return ResponseEntity.ok(Map.of("code", 200, "message", "改名成功", "data", pet));
    }

    @GetMapping("/growth-roadmap")
    public ResponseEntity<?> growthRoadmap() {
        User user = currentUserProvider.getCurrentUser();
        try {
            UserPetService.PetStatus status = userPetService.getPetStatus(user.getId());

            List<Map<String, Object>> stages = List.of(
                    Map.of("stage", 1, "name", "幼年期", "requiredLevel", 1, "unlocked", status.getLevel() >= 1),
                    Map.of("stage", 2, "name", "青年期", "requiredLevel", 5, "unlocked", status.getLevel() >= 5),
                    Map.of("stage", 3, "name", "完全体", "requiredLevel", 10, "unlocked", status.getLevel() >= 10)
            );

            return ResponseEntity.ok(Map.of("code", 200, "data", Map.of("currentLevel", status.getLevel(), "stages", stages)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("code", 400, "message", e.getMessage()));
        }
    }

    public static class RenamePetRequest {
        public String name;
    }
}
