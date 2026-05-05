package com.busbooking.bus_booking_system.service;

import com.busbooking.bus_booking_system.entity.LoginLog;
import com.busbooking.bus_booking_system.entity.SmsCode;
import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.entity.UserAuth;
import com.busbooking.bus_booking_system.repository.LoginLogRepository;
import com.busbooking.bus_booking_system.repository.SmsCodeRepository;
import com.busbooking.bus_booking_system.repository.UserAuthRepository;
import com.busbooking.bus_booking_system.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

/**
 * 认证服务 - 处理用户认证相关的业务逻辑
 * 支持手机号 + 短信验证码的注册和登录流程
 */
@Service
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private static final String AUTH_TYPE_MOBILE = "mobile";
    private static final String CODE_TYPE_REGISTER = "register";
    private static final String CODE_TYPE_LOGIN = "login";
    private static final int SMS_CODE_VALIDITY_MINUTES = 10;

    private final UserService userService;
    private final UserAuthRepository userAuthRepository;
    private final SmsCodeRepository smsCodeRepository;
    private final LoginLogRepository loginLogRepository;
    private final JwtUtil jwtUtil;

    public AuthService(UserService userService,
                      UserAuthRepository userAuthRepository,
                      SmsCodeRepository smsCodeRepository,
                      LoginLogRepository loginLogRepository,
                      JwtUtil jwtUtil) {
        this.userService = userService;
        this.userAuthRepository = userAuthRepository;
        this.smsCodeRepository = smsCodeRepository;
        this.loginLogRepository = loginLogRepository;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 生成短信验证码
     */
    public void generateSmsCode(String mobile, String codeType) {
        logger.info("Generating SMS code for mobile: {}, type: {}", mobile, codeType);

        // 生成6位数字验证码
        String code = String.format("%06d", new Random().nextInt(1000000));

        SmsCode smsCode = SmsCode.builder()
                .mobile(mobile)
                .code(code)
                .codeType(codeType)
                .isUsed(false)
                .expireTime(LocalDateTime.now().plusMinutes(SMS_CODE_VALIDITY_MINUTES))
                .createdAt(LocalDateTime.now())
                .build();

        smsCodeRepository.save(smsCode);
        logger.info("SMS code generated for mobile: {}", mobile);

        // TODO: 调用真实的SMS服务发送验证码
        logger.info("SMS Code for {}: {} (for testing only, expires in {} minutes)",
                mobile, code, SMS_CODE_VALIDITY_MINUTES);
    }

    /**
     * 验证短信验证码
     */
    public boolean verifySmsCode(String mobile, String code, String codeType) {
        logger.info("Verifying SMS code for mobile: {}, type: {}", mobile, codeType);

        Optional<SmsCode> smsCodeOpt = smsCodeRepository.findByMobileAndCodeAndCodeType(mobile, code, codeType);

        if (smsCodeOpt.isEmpty()) {
            logger.warn("SMS code not found for mobile: {}", mobile);
            return false;
        }

        SmsCode smsCode = smsCodeOpt.get();

        // 检查是否已过期
        if (LocalDateTime.now().isAfter(smsCode.getExpireTime())) {
            logger.warn("SMS code expired for mobile: {}", mobile);
            return false;
        }

        // 检查是否已使用
        if (smsCode.getIsUsed()) {
            logger.warn("SMS code already used for mobile: {}", mobile);
            return false;
        }

        // 标记为已使用
        smsCode.setIsUsed(true);
        smsCode.setUsedAt(LocalDateTime.now());
        smsCodeRepository.save(smsCode);

        logger.info("SMS code verified successfully for mobile: {}", mobile);
        return true;
    }

    /**
     * 注册用户
     */
    public User register(String mobile, String smsCode, String nickname, String constellation) {
        logger.info("Registering user with mobile: {}", mobile);

        // 验证验证码
        if (!verifySmsCode(mobile, smsCode, CODE_TYPE_REGISTER)) {
            throw new RuntimeException("验证码无效或已过期");
        }

        // 创建用户
        User user = userService.createUser(mobile, nickname, constellation);

        // 创建手机号认证记录
        UserAuth userAuth = UserAuth.builder()
                .userId(user.getId())
                .authType(AUTH_TYPE_MOBILE)
                .authKey(mobile)
                .isPrimary(true)
                .verified(true)
                .verifiedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        userAuthRepository.save(userAuth);

        logger.info("User registered successfully with mobile: {}", mobile);
        return user;
    }

    /**
     * 登录用户
     */
    public String login(String mobile, String smsCode, String userAgent, String ipAddress) {
        logger.info("Logging in user with mobile: {}", mobile);

        // 验证验证码
        if (!verifySmsCode(mobile, smsCode, CODE_TYPE_LOGIN)) {
            logger.warn("Login failed for mobile: {} - Invalid SMS code", mobile);
            recordLoginLog(null, false, "验证码无效", userAgent, ipAddress);
            throw new RuntimeException("验证码无效或已过期");
        }

        // 查询用户
        User user = userService.getUserByMobile(mobile)
                .orElseThrow(() -> {
                    logger.warn("Login failed for mobile: {} - User not found", mobile);
                    recordLoginLog(null, false, "用户不存在", userAgent, ipAddress);
                    return new RuntimeException("用户不存在");
                });

        // 检查用户状态
        if (user.getStatus() != 1) {
            logger.warn("Login failed for mobile: {} - User account disabled", mobile);
            recordLoginLog(user.getId(), false, "账户已禁用", userAgent, ipAddress);
            throw new RuntimeException("账户已禁用");
        }

        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUid());

        // 记录登录日志
        recordLoginLog(user.getId(), true, null, userAgent, ipAddress);

        logger.info("User logged in successfully with mobile: {}", mobile);
        return token;
    }

    /**
     * 记录登录日志
     */
    private void recordLoginLog(Long userId, boolean success, String failureReason, String userAgent, String ipAddress) {
        try {
            LoginLog loginLog = LoginLog.builder()
                    .userId(userId)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .loginType("mobile_app")
                    .loginStatus(success ? 1 : 0)
                    .failureReason(failureReason)
                    .createdAt(LocalDateTime.now())
                    .build();
            loginLogRepository.save(loginLog);
        } catch (Exception e) {
            logger.error("Failed to record login log", e);
        }
    }

    /**
     * 请求登录验证码
     */
    public void requestLoginCode(String mobile) {
        logger.info("Requesting login code for mobile: {}", mobile);

        // 检查用户是否存在
        if (userService.getUserByMobile(mobile).isEmpty()) {
            throw new RuntimeException("用户不存在");
        }

        generateSmsCode(mobile, CODE_TYPE_LOGIN);
    }

    /**
     * 请求注册验证码
     */
    public void requestRegisterCode(String mobile) {
        logger.info("Requesting register code for mobile: {}", mobile);

        // 检查手机号是否已注册
        if (userService.getUserByMobile(mobile).isPresent()) {
            throw new RuntimeException("手机号已被注册");
        }

        generateSmsCode(mobile, CODE_TYPE_REGISTER);
    }
}
