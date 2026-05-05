package com.busbooking.bus_booking_system.service;

import com.busbooking.bus_booking_system.entity.UserPet;
import com.busbooking.bus_booking_system.repository.UserPetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 用户虚拟玩具服务 - 处理虚拟养成系统的业务逻辑
 * 支持：喂食、抚摸、互动、成长等功能
 */
@Service
@Transactional
public class UserPetService {

    private static final Logger logger = LoggerFactory.getLogger(UserPetService.class);

    private final UserPetRepository userPetRepository;
    private final UserService userService;

    // 常量定义
    private static final int INITIAL_MOOD = 100;
    private static final int INITIAL_ENERGY = 100;
    private static final int MOOD_DECAY_PER_HOUR = 5;
    private static final int ENERGY_DECAY_PER_HOUR = 10;
    private static final int FEED_MOOD_GAIN = 10;
    private static final int FEED_ENERGY_GAIN = 30;
    private static final int STROKE_MOOD_GAIN = 15;
    private static final int EXP_PER_FEED = 5;
    private static final int EXP_PER_STROKE = 10;
    private static final int EXP_TO_NEXT_LEVEL = 100;

    public UserPetService(UserPetRepository userPetRepository, UserService userService) {
        this.userPetRepository = userPetRepository;
        this.userService = userService;
    }

    /**
     * 为用户创建初始虚拟玩具
     */
    public UserPet createInitialPet(Long userId, String petType) {
        logger.info("Creating initial pet for user: {}, petType: {}", userId, petType);

        // 检查用户是否已有宠物
        if (userPetRepository.existsByUserId(userId)) {
            throw new RuntimeException("用户已有虚拟玩具");
        }

        UserPet pet = UserPet.builder()
                .userId(userId)
                .petName(petType + "-" + System.currentTimeMillis() % 1000)
                .petType(petType)
                .level(1)
                .experience(0)
                .moodValue(INITIAL_MOOD)
                .energyValue(INITIAL_ENERGY)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        UserPet savedPet = userPetRepository.save(pet);
        logger.info("Initial pet created successfully for user: {}", userId);
        return savedPet;
    }

    /**
     * 获取用户的虚拟玩具
     */
    public UserPet getPet(Long userId) {
        logger.debug("Fetching pet for user: {}", userId);

        return userPetRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("用户没有虚拟玩具"));
    }

    /**
     * 获取用户玩具，不存在则按星座初始化
     */
    public UserPet getOrCreatePet(Long userId, String constellation) {
        Optional<UserPet> existing = userPetRepository.findByUserId(userId);
        if (existing.isPresent()) {
            return existing.get();
        }
        String petType = (constellation == null || constellation.isBlank()) ? "白羊座" : constellation;
        return createInitialPet(userId, petType);
    }

    /**
     * 喂食玩具
     */
    public UserPet feedPet(Long userId) {
        logger.info("Feeding pet for user: {}", userId);

        UserPet pet = getPet(userId);

        // 增加能量值和心情值
        pet.setEnergyValue(Math.min(100, pet.getEnergyValue() + FEED_ENERGY_GAIN));
        pet.setMoodValue(Math.min(100, pet.getMoodValue() + FEED_MOOD_GAIN));

        // 增加经验值
        pet.setExperience(pet.getExperience() + EXP_PER_FEED);
        checkLevelUp(pet);

        pet.setLastFedAt(LocalDateTime.now());
        pet.setUpdatedAt(LocalDateTime.now());

        UserPet updatedPet = userPetRepository.save(pet);
        logger.info("Pet fed successfully for user: {}", userId);
        return updatedPet;
    }

    /**
     * 抚摸玩具
     */
    public UserPet strokePet(Long userId) {
        logger.info("Stroking pet for user: {}", userId);

        UserPet pet = getPet(userId);

        // 增加心情值
        pet.setMoodValue(Math.min(100, pet.getMoodValue() + STROKE_MOOD_GAIN));

        // 能量消耗
        pet.setEnergyValue(Math.max(0, pet.getEnergyValue() - 5));

        // 增加经验值
        pet.setExperience(pet.getExperience() + EXP_PER_STROKE);
        checkLevelUp(pet);

        pet.setLastStrokedAt(LocalDateTime.now());
        pet.setUpdatedAt(LocalDateTime.now());

        UserPet updatedPet = userPetRepository.save(pet);
        logger.info("Pet stroked successfully for user: {}", userId);
        return updatedPet;
    }

    /**
     * 检查和执行等级提升
     */
    private void checkLevelUp(UserPet pet) {
        int newLevel = pet.getExperience() / EXP_TO_NEXT_LEVEL + 1;
        if (newLevel > pet.getLevel()) {
            pet.setLevel(newLevel);
            // 记录日志：宠物升级
            logger.info("Pet leveled up for user: {}, new level: {}", pet.getUserId(), newLevel);

            // TODO: 根据等级变化触发其他逻辑（外观变化、能力增强等）
        }
    }

    /**
     * 获取玩具的当前状态
     */
    public PetStatus getPetStatus(Long userId) {
        logger.debug("Getting pet status for user: {}", userId);

        UserPet pet = getPet(userId);

        // 计算状态衰减（基于上次更新的时间）
        LocalDateTime now = LocalDateTime.now();
        long hoursElapsed = java.time.temporal.ChronoUnit.HOURS.between(pet.getUpdatedAt(), now);

        Integer currentMood = Math.max(0, pet.getMoodValue() - (int) (hoursElapsed * MOOD_DECAY_PER_HOUR));
        Integer currentEnergy = Math.max(0, pet.getEnergyValue() - (int) (hoursElapsed * ENERGY_DECAY_PER_HOUR));

        String status = determinePetStatus(currentMood, currentEnergy);

        return PetStatus.builder()
                .petId(pet.getId())
                .petName(pet.getPetName())
                .petType(pet.getPetType())
                .level(pet.getLevel())
                .experience(pet.getExperience())
                .moodValue(currentMood)
                .energyValue(currentEnergy)
                .status(status)
                .lastFedAt(pet.getLastFedAt())
                .lastStrokedAt(pet.getLastStrokedAt())
                .build();
    }

    /**
     * 判断玩具的当前状态文字描述
     */
    private String determinePetStatus(Integer mood, Integer energy) {
        if (energy < 20) {
            return "疲惫";
        }
        if (mood < 20) {
            return "难过";
        }
        if (mood >= 80 && energy >= 80) {
            return "开心";
        }
        if (mood >= 60 && energy >= 60) {
            return "满足";
        }
        return "正常";
    }

    /**
     * 更新玩具名称
     */
    public UserPet renamePet(Long userId, String newName) {
        logger.info("Renaming pet for user: {}", userId);

        UserPet pet = getPet(userId);
        pet.setPetName(newName);
        pet.setUpdatedAt(LocalDateTime.now());

        UserPet updatedPet = userPetRepository.save(pet);
        logger.info("Pet renamed successfully for user: {}", userId);
        return updatedPet;
    }

    /**
     * 外部任务奖励经验值（签到、写日记等）
     */
    public UserPet rewardExperience(Long userId, Integer expReward) {
        UserPet pet = userPetRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("用户没有虚拟玩具"));
        pet.setExperience(pet.getExperience() + Math.max(0, expReward));
        checkLevelUp(pet);
        pet.setUpdatedAt(LocalDateTime.now());
        return userPetRepository.save(pet);
    }

    /**
     * 玩具状态数据结构
     */
    public static class PetStatus {
        private Long petId;
        private String petName;
        private String petType;
        private Integer level;
        private Integer experience;
        private Integer moodValue;
        private Integer energyValue;
        private String status;
        private LocalDateTime lastFedAt;
        private LocalDateTime lastStrokedAt;

        // Builder pattern
        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private Long petId;
            private String petName;
            private String petType;
            private Integer level;
            private Integer experience;
            private Integer moodValue;
            private Integer energyValue;
            private String status;
            private LocalDateTime lastFedAt;
            private LocalDateTime lastStrokedAt;

            public Builder petId(Long petId) { this.petId = petId; return this; }
            public Builder petName(String petName) { this.petName = petName; return this; }
            public Builder petType(String petType) { this.petType = petType; return this; }
            public Builder level(Integer level) { this.level = level; return this; }
            public Builder experience(Integer experience) { this.experience = experience; return this; }
            public Builder moodValue(Integer moodValue) { this.moodValue = moodValue; return this; }
            public Builder energyValue(Integer energyValue) { this.energyValue = energyValue; return this; }
            public Builder status(String status) { this.status = status; return this; }
            public Builder lastFedAt(LocalDateTime lastFedAt) { this.lastFedAt = lastFedAt; return this; }
            public Builder lastStrokedAt(LocalDateTime lastStrokedAt) { this.lastStrokedAt = lastStrokedAt; return this; }

            public PetStatus build() {
                PetStatus ps = new PetStatus();
                ps.petId = this.petId;
                ps.petName = this.petName;
                ps.petType = this.petType;
                ps.level = this.level;
                ps.experience = this.experience;
                ps.moodValue = this.moodValue;
                ps.energyValue = this.energyValue;
                ps.status = this.status;
                ps.lastFedAt = this.lastFedAt;
                ps.lastStrokedAt = this.lastStrokedAt;
                return ps;
            }
        }

        // Getters
        public Long getPetId() { return petId; }
        public String getPetName() { return petName; }
        public String getPetType() { return petType; }
        public Integer getLevel() { return level; }
        public Integer getExperience() { return experience; }
        public Integer getMoodValue() { return moodValue; }
        public Integer getEnergyValue() { return energyValue; }
        public String getStatus() { return status; }
        public LocalDateTime getLastFedAt() { return lastFedAt; }
        public LocalDateTime getLastStrokedAt() { return lastStrokedAt; }
    }
}
