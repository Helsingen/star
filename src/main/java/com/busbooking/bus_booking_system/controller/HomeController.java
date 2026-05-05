package com.busbooking.bus_booking_system.controller;

import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.repository.EmotionDiaryRepository;
import com.busbooking.bus_booking_system.security.CurrentUserProvider;
import com.busbooking.bus_booking_system.service.CheckInService;
import com.busbooking.bus_booking_system.service.ConstellationService;
import com.busbooking.bus_booking_system.service.UserPetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    private final CurrentUserProvider currentUserProvider;
    private final ConstellationService constellationService;
    private final CheckInService checkInService;
    private final UserPetService userPetService;
    private final EmotionDiaryRepository emotionDiaryRepository;

    public HomeController(CurrentUserProvider currentUserProvider,
                          ConstellationService constellationService,
                          CheckInService checkInService,
                          UserPetService userPetService,
                          EmotionDiaryRepository emotionDiaryRepository) {
        this.currentUserProvider = currentUserProvider;
        this.constellationService = constellationService;
        this.checkInService = checkInService;
        this.userPetService = userPetService;
        this.emotionDiaryRepository = emotionDiaryRepository;
    }

    @GetMapping("/overview")
    public ResponseEntity<?> overview() {
        User user = currentUserProvider.getCurrentUser();

        Map<String, Object> data = new HashMap<>();
        data.put("welcome", "欢迎回来，" + (user.getConstellation() == null ? "小仙女" : user.getConstellation() + "小仙女"));
        data.put("constellation", user.getConstellation());
        data.put("todayFortune", constellationService.getFortune(user.getConstellation() == null ? "白羊座" : user.getConstellation()));
        data.put("checkIn", checkInService.getTodayStatus(user.getId()));
        data.put("diaryCount", emotionDiaryRepository.countByUserId(user.getId()));

        try {
            data.put("petQuickCard", userPetService.getPetStatus(user.getId()));
        } catch (RuntimeException e) {
            data.put("petQuickCard", null);
        }

        return ResponseEntity.ok(Map.of("code", 200, "data", data));
    }
}

