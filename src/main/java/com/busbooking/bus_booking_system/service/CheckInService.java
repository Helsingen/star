package com.busbooking.bus_booking_system.service;

import com.busbooking.bus_booking_system.entity.DailyCheckIn;
import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.repository.DailyCheckInRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CheckInService {

    private static final int BASE_STARLIGHT_REWARD = 10;
    private static final int BASE_GROWTH_REWARD = 20;

    private final DailyCheckInRepository dailyCheckInRepository;
    private final StarlightService starlightService;
    private final UserPetService userPetService;

    public CheckInService(DailyCheckInRepository dailyCheckInRepository,
                          StarlightService starlightService,
                          UserPetService userPetService) {
        this.dailyCheckInRepository = dailyCheckInRepository;
        this.starlightService = starlightService;
        this.userPetService = userPetService;
    }

    public CheckInResult checkInToday(User user) {
        LocalDate today = LocalDate.now();
        if (dailyCheckInRepository.findByUserIdAndCheckInDate(user.getId(), today).isPresent()) {
            throw new RuntimeException("今日已签到，请明天再来");
        }

        int streak = calculateStreakDays(user.getId(), today.minusDays(1)) + 1;
        int starlightReward = BASE_STARLIGHT_REWARD + Math.min(7, streak);
        int growthReward = BASE_GROWTH_REWARD;

        DailyCheckIn checkIn = DailyCheckIn.builder()
                .userId(user.getId())
                .checkInDate(today)
                .streakDays(streak)
                .starlightReward(starlightReward)
                .growthReward(growthReward)
                .build();
        DailyCheckIn saved = dailyCheckInRepository.save(checkIn);

        starlightService.award(user.getId(), starlightReward, "CHECK_IN", String.valueOf(saved.getId()), "每日签到奖励");
        try {
            userPetService.rewardExperience(user.getId(), growthReward);
        } catch (RuntimeException ignored) {
            // 用户还没创建玩具时不阻塞签到
        }

        return new CheckInResult(saved.getCheckInDate(), streak, starlightReward, growthReward);
    }

    public TodayCheckInStatus getTodayStatus(Long userId) {
        LocalDate today = LocalDate.now();
        boolean checked = dailyCheckInRepository.findByUserIdAndCheckInDate(userId, today).isPresent();
        int streak = checked ? calculateStreakDays(userId, today) : calculateStreakDays(userId, today.minusDays(1));
        return new TodayCheckInStatus(today, checked, Math.max(streak, 0));
    }

    public List<LocalDate> monthCheckInDates(Long userId, YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        return dailyCheckInRepository.findByUserIdAndCheckInDateBetweenOrderByCheckInDateAsc(userId, start, end)
                .stream()
                .map(DailyCheckIn::getCheckInDate)
                .collect(Collectors.toList());
    }

    public long totalCheckInCount(Long userId) {
        return dailyCheckInRepository.countByUserId(userId);
    }

    private int calculateStreakDays(Long userId, LocalDate anchorDate) {
        int streak = 0;
        LocalDate cursor = anchorDate;
        while (dailyCheckInRepository.findByUserIdAndCheckInDate(userId, cursor).isPresent()) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    public record CheckInResult(LocalDate checkInDate, int streakDays, int starlightReward, int growthReward) {
    }

    public record TodayCheckInStatus(LocalDate serverDate, boolean checkedIn, int streakDays) {
    }
}
