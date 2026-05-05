package com.busbooking.bus_booking_system.service;

import com.busbooking.bus_booking_system.entity.Constellation;
import com.busbooking.bus_booking_system.repository.ConstellationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 星座服务 - 处理星座信息和运势相关的业务逻辑
 */
@Service
@Transactional
public class ConstellationService {

    private static final Logger logger = LoggerFactory.getLogger(ConstellationService.class);

    private final ConstellationRepository constellationRepository;

    public ConstellationService(ConstellationRepository constellationRepository) {
        this.constellationRepository = constellationRepository;
    }

    /**
     * 获取所有星座信息
     */
    public List<Constellation> getAllConstellations() {
        logger.debug("Fetching all constellations");
        return constellationRepository.findAll();
    }

    /**
     * 根据名称查询星座信息
     */
    public Constellation getConstellationByName(String name) {
        logger.debug("Fetching constellation by name: {}", name);

        return constellationRepository.findByConstellationName(name)
                .orElseThrow(() -> new RuntimeException("星座不存在"));
    }

    /**
     * 根据日期查询对应的星座
     * 格式: MM-DD
     */
    public Constellation getConstellationByDate(String date) {
        logger.debug("Fetching constellation by date: {}", date);

        // 解析日期 (MM-DD)
        String[] parts = date.split("-");
        if (parts.length != 2) {
            throw new RuntimeException("日期格式错误，应为 MM-DD");
        }

        int month = Integer.parseInt(parts[0]);
        int day = Integer.parseInt(parts[1]);

        return getConstellationByMonthDay(month, day);
    }

    /**
     * 根据月日获取星座
     */
    private Constellation getConstellationByMonthDay(int month, int day) {
        String constellation = determineConstellation(month, day);
        return getConstellationByName(constellation);
    }

    /**
     * 根据月日判断星座
     */
    private String determineConstellation(int month, int day) {
        if ((month == 3 && day >= 21) || (month == 4 && day <= 19)) {
            return "白羊座";
        } else if ((month == 4 && day >= 20) || (month == 5 && day <= 20)) {
            return "金牛座";
        } else if ((month == 5 && day >= 21) || (month == 6 && day <= 20)) {
            return "双子座";
        } else if ((month == 6 && day >= 21) || (month == 7 && day <= 22)) {
            return "巨蟹座";
        } else if ((month == 7 && day >= 23) || (month == 8 && day <= 22)) {
            return "狮子座";
        } else if ((month == 8 && day >= 23) || (month == 9 && day <= 22)) {
            return "处女座";
        } else if ((month == 9 && day >= 23) || (month == 10 && day <= 22)) {
            return "天秤座";
        } else if ((month == 10 && day >= 23) || (month == 11 && day <= 21)) {
            return "天蝎座";
        } else if ((month == 11 && day >= 22) || (month == 12 && day <= 21)) {
            return "射手座";
        } else if ((month == 12 && day >= 22) || (month == 1 && day <= 19)) {
            return "摩羯座";
        } else if ((month == 1 && day >= 20) || (month == 2 && day <= 18)) {
            return "水瓶座";
        } else if ((month == 2 && day >= 19) || (month == 3 && day <= 20)) {
            return "双鱼座";
        } else {
            throw new RuntimeException("日期无效");
        }
    }

    /**
     * 创建星座（管理员功能）
     */
    public Constellation createConstellation(String name, String iconUrl, String description,
                                            String dateRange, String characteristics) {
        logger.info("Creating constellation: {}", name);

        // 检查星座是否已存在
        if (constellationRepository.findByConstellationName(name).isPresent()) {
            throw new RuntimeException("星座已存在");
        }

        Constellation constellation = Constellation.builder()
                .constellationName(name)
                .iconUrl(iconUrl)
                .description(description)
                .dateRange(dateRange)
                .characteristics(characteristics)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Constellation savedConstellation = constellationRepository.save(constellation);
        logger.info("Constellation created successfully: {}", name);
        return savedConstellation;
    }

    /**
     * 获取星座运势（模拟实现）
     * 实际应用中应该集成第三方运势API或数据库
     */
    public ConstellationFortune getFortune(String constellationName) {
        logger.info("Fetching fortune for constellation: {}", constellationName);

        Constellation constellation = getConstellationByName(constellationName);

        // 模拟运势数据
        ConstellationFortune fortune = new ConstellationFortune();
        fortune.setConstellation(constellationName);
        fortune.setDate(LocalDateTime.now().toLocalDate().toString());
        fortune.setLoveScore(75 + (int) (Math.random() * 25)); // 0-100
        fortune.setCareerScore(70 + (int) (Math.random() * 30));
        fortune.setMoneyScore(60 + (int) (Math.random() * 40));
        fortune.setHealthScore(80 + (int) (Math.random() * 20));
        fortune.setLuckyColor(getRandomLuckyColor());
        fortune.setLuckyNumber((int) (1 + Math.random() * 99));
        fortune.setAdvice(generateDailyAdvice());

        return fortune;
    }

    /**
     * 获取随机幸运色
     */
    private String getRandomLuckyColor() {
        String[] colors = {"红色", "蓝色", "绿色", "黄色", "紫色", "粉色", "金色", "银色"};
        return colors[(int) (Math.random() * colors.length)];
    }

    /**
     * 生成每日建议
     */
    private String generateDailyAdvice() {
        String[] advices = {
            "今天是充满希望的一天，坚持你的梦想！",
            "保持积极心态，好运就在眼前。",
            "注意健康，适当休息，为明天储备能量。",
            "与朋友保持联系，分享快乐时光。",
            "今天是反思和规划的好时机。",
            "勇敢面对挑战，你能行！",
            "今天适合学习新东西，拓展知识。",
            "保持耐心，成功需要时间。"
        };
        return advices[(int) (Math.random() * advices.length)];
    }

    /**
     * 星座运势数据结构
     */
    public static class ConstellationFortune {
        private String constellation;
        private String date;
        private Integer loveScore;
        private Integer careerScore;
        private Integer moneyScore;
        private Integer healthScore;
        private String luckyColor;
        private Integer luckyNumber;
        private String advice;

        // Getters and Setters
        public String getConstellation() { return constellation; }
        public void setConstellation(String constellation) { this.constellation = constellation; }

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }

        public Integer getLoveScore() { return loveScore; }
        public void setLoveScore(Integer loveScore) { this.loveScore = loveScore; }

        public Integer getCareerScore() { return careerScore; }
        public void setCareerScore(Integer careerScore) { this.careerScore = careerScore; }

        public Integer getMoneyScore() { return moneyScore; }
        public void setMoneyScore(Integer moneyScore) { this.moneyScore = moneyScore; }

        public Integer getHealthScore() { return healthScore; }
        public void setHealthScore(Integer healthScore) { this.healthScore = healthScore; }

        public String getLuckyColor() { return luckyColor; }
        public void setLuckyColor(String luckyColor) { this.luckyColor = luckyColor; }

        public Integer getLuckyNumber() { return luckyNumber; }
        public void setLuckyNumber(Integer luckyNumber) { this.luckyNumber = luckyNumber; }

        public String getAdvice() { return advice; }
        public void setAdvice(String advice) { this.advice = advice; }
    }
}
