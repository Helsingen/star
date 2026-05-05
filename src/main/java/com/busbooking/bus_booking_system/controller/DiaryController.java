package com.busbooking.bus_booking_system.controller;

import com.busbooking.bus_booking_system.entity.EmotionDiary;
import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.security.CurrentUserProvider;
import com.busbooking.bus_booking_system.service.EmotionDiaryService;
import com.busbooking.bus_booking_system.service.StarlightService;
import com.busbooking.bus_booking_system.service.UserPetService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.Map;

@RestController
@RequestMapping("/api/diaries")
public class DiaryController {

    private static final int DIARY_STARLIGHT_REWARD = 5;
    private static final int DIARY_GROWTH_REWARD = 8;

    private final CurrentUserProvider currentUserProvider;
    private final EmotionDiaryService emotionDiaryService;
    private final StarlightService starlightService;
    private final UserPetService userPetService;

    public DiaryController(CurrentUserProvider currentUserProvider,
                           EmotionDiaryService emotionDiaryService,
                           StarlightService starlightService,
                           UserPetService userPetService) {
        this.currentUserProvider = currentUserProvider;
        this.emotionDiaryService = emotionDiaryService;
        this.starlightService = starlightService;
        this.userPetService = userPetService;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody DiaryRequest request) {
        User user = currentUserProvider.getCurrentUser();
        EmotionDiary diary = emotionDiaryService.createDiary(
                user.getId(),
                request.moodLevel,
                request.moodTag,
                request.content,
                request.isPublic
        );

        starlightService.award(user.getId(), DIARY_STARLIGHT_REWARD, "EMOTION_DIARY", String.valueOf(diary.getId()), "记录情绪奖励");
        try {
            userPetService.rewardExperience(user.getId(), DIARY_GROWTH_REWARD);
        } catch (RuntimeException ignored) {
            // 未创建玩具时不阻塞日记
        }

        return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "记录成功",
                "reward", Map.of("starlight", DIARY_STARLIGHT_REWARD, "growth", DIARY_GROWTH_REWARD),
                "data", diary
        ));
    }

    @GetMapping
    public ResponseEntity<?> list(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size) {
        User user = currentUserProvider.getCurrentUser();
        Page<EmotionDiary> diaries = emotionDiaryService.getUserDiaries(user.getId(), page, size);
        return ResponseEntity.ok(Map.of("code", 200, "data", diaries));
    }

    @PutMapping("/{diaryId}")
    public ResponseEntity<?> update(@PathVariable Long diaryId, @RequestBody DiaryRequest request) {
        User user = currentUserProvider.getCurrentUser();
        EmotionDiary existing = emotionDiaryService.getDiary(diaryId);
        if (!isOwner(user, existing)) {
            return ResponseEntity.status(403).body(Map.of("code", 403, "message", "无权操作该日记"));
        }

        EmotionDiary updated = emotionDiaryService.updateDiary(
                diaryId,
                request.moodLevel,
                request.moodTag,
                request.content,
                request.isPublic
        );
        return ResponseEntity.ok(Map.of("code", 200, "message", "更新成功", "data", updated));
    }

    @DeleteMapping("/{diaryId}")
    public ResponseEntity<?> delete(@PathVariable Long diaryId) {
        User user = currentUserProvider.getCurrentUser();
        EmotionDiary existing = emotionDiaryService.getDiary(diaryId);
        if (!isOwner(user, existing)) {
            return ResponseEntity.status(403).body(Map.of("code", 403, "message", "无权操作该日记"));
        }

        emotionDiaryService.deleteDiary(diaryId);
        return ResponseEntity.ok(Map.of("code", 200, "message", "删除成功"));
    }

    @GetMapping("/reports/monthly")
    public ResponseEntity<?> monthlyReport(@RequestParam(required = false) String month) {
        User user = currentUserProvider.getCurrentUser();
        YearMonth yearMonth = (month == null || month.isBlank()) ? YearMonth.now() : YearMonth.parse(month);
        return ResponseEntity.ok(Map.of("code", 200, "data", emotionDiaryService.getMonthlyReport(user.getId(), yearMonth)));
    }

    private boolean isOwner(User user, EmotionDiary diary) {
        return diary.getUserId().equals(user.getId());
    }

    public static class DiaryRequest {
        public Integer moodLevel;
        public String moodTag;
        public String content;
        public Boolean isPublic;
    }
}
