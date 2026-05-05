package com.busbooking.bus_booking_system.service;

import com.busbooking.bus_booking_system.entity.EmotionDiary;
import com.busbooking.bus_booking_system.repository.EmotionDiaryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

/**
 * 情绪日记服务 - 处理情绪日记相关的业务逻辑
 */
@Service
@Transactional
public class EmotionDiaryService {

    private static final Logger logger = LoggerFactory.getLogger(EmotionDiaryService.class);

    private final EmotionDiaryRepository emotionDiaryRepository;

    public EmotionDiaryService(EmotionDiaryRepository emotionDiaryRepository) {
        this.emotionDiaryRepository = emotionDiaryRepository;
    }

    /**
     * 创建情绪日记
     */
    public EmotionDiary createDiary(Long userId, Integer moodLevel, String moodTag, String content, Boolean isPublic) {
        logger.info("Creating emotion diary for user: {}", userId);

        EmotionDiary diary = EmotionDiary.builder()
                .userId(userId)
                .moodLevel(moodLevel)
                .moodTag(moodTag)
                .content(content)
                .isPublic(isPublic != null ? isPublic : false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        EmotionDiary savedDiary = emotionDiaryRepository.save(diary);
        logger.info("Emotion diary created successfully for user: {}", userId);
        return savedDiary;
    }

    /**
     * 更新情绪日记
     */
    public EmotionDiary updateDiary(Long diaryId, Integer moodLevel, String moodTag, String content, Boolean isPublic) {
        logger.info("Updating emotion diary with id: {}", diaryId);

        EmotionDiary diary = emotionDiaryRepository.findById(diaryId)
                .orElseThrow(() -> new RuntimeException("日记不存在"));

        if (moodLevel != null) {
            diary.setMoodLevel(moodLevel);
        }
        if (moodTag != null) {
            diary.setMoodTag(moodTag);
        }
        if (content != null) {
            diary.setContent(content);
        }
        if (isPublic != null) {
            diary.setIsPublic(isPublic);
        }
        diary.setUpdatedAt(LocalDateTime.now());

        EmotionDiary updatedDiary = emotionDiaryRepository.save(diary);
        logger.info("Emotion diary updated successfully with id: {}", diaryId);
        return updatedDiary;
    }

    /**
     * 删除情绪日记
     */
    public void deleteDiary(Long diaryId) {
        logger.info("Deleting emotion diary with id: {}", diaryId);

        EmotionDiary diary = emotionDiaryRepository.findById(diaryId)
                .orElseThrow(() -> new RuntimeException("日记不存在"));

        emotionDiaryRepository.delete(diary);
        logger.info("Emotion diary deleted successfully with id: {}", diaryId);
    }

    /**
     * 获取用户的日记列表（分页）
     */
    public Page<EmotionDiary> getUserDiaries(Long userId, int page, int size) {
        logger.debug("Fetching diaries for user: {}, page: {}, size: {}", userId, page, size);

        Pageable pageable = PageRequest.of(page, size);
        return emotionDiaryRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * 获取用户的日记列表（按日期范围）
     */
    public List<EmotionDiary> getUserDiariesByDateRange(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        logger.debug("Fetching diaries for user: {} between {} and {}", userId, startTime, endTime);

        return emotionDiaryRepository.findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(userId, startTime, endTime);
    }

    /**
     * 获取用户某个月的周报数据
     */
    public DiaryMonthlyReport getMonthlyReport(Long userId, YearMonth yearMonth) {
        logger.info("Generating monthly report for user: {}, month: {}", userId, yearMonth);

        LocalDateTime startTime = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endTime = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        List<EmotionDiary> diaries = getUserDiariesByDateRange(userId, startTime, endTime);

        // 计算平均心情等级
        double averageMoodLevel = diaries.stream()
                .mapToInt(EmotionDiary::getMoodLevel)
                .average()
                .orElse(0.0);

        // 统计各心情等级的数量
        long happyCount = diaries.stream().filter(d -> d.getMoodLevel() == 5).count();
        long goodCount = diaries.stream().filter(d -> d.getMoodLevel() == 4).count();
        long neutralCount = diaries.stream().filter(d -> d.getMoodLevel() == 3).count();
        long sadCount = diaries.stream().filter(d -> d.getMoodLevel() == 2).count();
        long veryVadCount = diaries.stream().filter(d -> d.getMoodLevel() == 1).count();

        return DiaryMonthlyReport.builder()
                .userId(userId)
                .month(yearMonth.toString())
                .totalDiaries(diaries.size())
                .averageMoodLevel(Math.round(averageMoodLevel * 100.0) / 100.0)
                .happyCount((int) happyCount)
                .goodCount((int) goodCount)
                .neutralCount((int) neutralCount)
                .sadCount((int) sadCount)
                .veryBadCount((int) veryVadCount)
                .build();
    }

    /**
     * 获取日记详情
     */
    public EmotionDiary getDiary(Long diaryId) {
        logger.debug("Fetching diary with id: {}", diaryId);

        return emotionDiaryRepository.findById(diaryId)
                .orElseThrow(() -> new RuntimeException("日记不存在"));
    }

    /**
     * 月度报告数据结构
     */
    public static class DiaryMonthlyReport {
        private Long userId;
        private String month;
        private Integer totalDiaries;
        private Double averageMoodLevel;
        private Integer happyCount;
        private Integer goodCount;
        private Integer neutralCount;
        private Integer sadCount;
        private Integer veryBadCount;

        public DiaryMonthlyReport(Long userId, String month, Integer totalDiaries, Double averageMoodLevel,
                                 Integer happyCount, Integer goodCount, Integer neutralCount,
                                 Integer sadCount, Integer veryBadCount) {
            this.userId = userId;
            this.month = month;
            this.totalDiaries = totalDiaries;
            this.averageMoodLevel = averageMoodLevel;
            this.happyCount = happyCount;
            this.goodCount = goodCount;
            this.neutralCount = neutralCount;
            this.sadCount = sadCount;
            this.veryBadCount = veryBadCount;
        }

        // Builder pattern
        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private Long userId;
            private String month;
            private Integer totalDiaries;
            private Double averageMoodLevel;
            private Integer happyCount;
            private Integer goodCount;
            private Integer neutralCount;
            private Integer sadCount;
            private Integer veryBadCount;

            public Builder userId(Long userId) {
                this.userId = userId;
                return this;
            }

            public Builder month(String month) {
                this.month = month;
                return this;
            }

            public Builder totalDiaries(Integer totalDiaries) {
                this.totalDiaries = totalDiaries;
                return this;
            }

            public Builder averageMoodLevel(Double averageMoodLevel) {
                this.averageMoodLevel = averageMoodLevel;
                return this;
            }

            public Builder happyCount(Integer happyCount) {
                this.happyCount = happyCount;
                return this;
            }

            public Builder goodCount(Integer goodCount) {
                this.goodCount = goodCount;
                return this;
            }

            public Builder neutralCount(Integer neutralCount) {
                this.neutralCount = neutralCount;
                return this;
            }

            public Builder sadCount(Integer sadCount) {
                this.sadCount = sadCount;
                return this;
            }

            public Builder veryBadCount(Integer veryBadCount) {
                this.veryBadCount = veryBadCount;
                return this;
            }

            public DiaryMonthlyReport build() {
                return new DiaryMonthlyReport(userId, month, totalDiaries, averageMoodLevel,
                        happyCount, goodCount, neutralCount, sadCount, veryBadCount);
            }
        }

        // Getters
        public Long getUserId() { return userId; }
        public String getMonth() { return month; }
        public Integer getTotalDiaries() { return totalDiaries; }
        public Double getAverageMoodLevel() { return averageMoodLevel; }
        public Integer getHappyCount() { return happyCount; }
        public Integer getGoodCount() { return goodCount; }
        public Integer getNeutralCount() { return neutralCount; }
        public Integer getSadCount() { return sadCount; }
        public Integer getVeryBadCount() { return veryBadCount; }
    }
}
