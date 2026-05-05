package com.busbooking.bus_booking_system.controller;

import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.service.AuthService;
import com.busbooking.bus_booking_system.service.UserService;
import com.busbooking.bus_booking_system.security.CurrentUserProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器 - 用户注册/登录/验证码
 *
 * 支持手机号 + 短信验证码的完整认证流程
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final UserService userService;
    private final CurrentUserProvider currentUserProvider;

    public AuthController(AuthService authService, UserService userService, CurrentUserProvider currentUserProvider) {
        this.authService = authService;
        this.userService = userService;
        this.currentUserProvider = currentUserProvider;
    }

    /**
     * 请求注册验证码
     *
     * @param request 包含手机号的请求
     * @return 提示信息
     */
    @PostMapping("/request-register-code")
    public ResponseEntity<?> requestRegisterCode(@RequestBody SmsCodeRequest request) {
        try {
            logger.info("Request register SMS code for mobile: {}", request.getMobile());
            authService.requestRegisterCode(request.getMobile());

            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "验证码已发送，请查收");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error requesting register code", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 请求登录验证码
     *
     * @param request 包含手机号的请求
     * @return 提示信息
     */
    @PostMapping("/request-login-code")
    public ResponseEntity<?> requestLoginCode(@RequestBody SmsCodeRequest request) {
        try {
            logger.info("Request login SMS code for mobile: {}", request.getMobile());
            authService.requestLoginCode(request.getMobile());

            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "验证码已发送，请查收");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error requesting login code", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 用户注册
     *
     * @param request 注册请求（包含手机号、验证码、昵称等）
     * @return JWT Token和用户信息
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            logger.info("Register user with mobile: {}", request.getMobile());

            // 注册用户
            User user = authService.register(
                    request.getMobile(),
                    request.getSmsCode(),
                    request.getNickname(),
                    request.getConstellation()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "注册成功");
            response.put("user", Map.of(
                    "userId", user.getId(),
                    "uid", user.getUid(),
                    "mobile", user.getMobile(),
                    "nickname", user.getNickname(),
                    "constellation", user.getConstellation()
            ));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error registering user", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 用户登录
     *
     * @param request 登录请求（包含手机号、验证码）
     * @return JWT Token
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request,
                                   @RequestHeader(value = "User-Agent", required = false) String userAgent,
                                   @RequestHeader(value = "X-Forwarded-For", required = false) String ipAddress) {
        try {
            logger.info("Login user with mobile: {}", request.getMobile());

            // 获取IP地址
            String clientIp = ipAddress != null ? ipAddress.split(",")[0] : "unknown";

            // 登录用户
            String token = authService.login(
                    request.getMobile(),
                    request.getSmsCode(),
                    userAgent,
                    clientIp
            );

            // 获取用户信息
            User user = userService.getUserByMobile(request.getMobile()).orElse(null);

            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "登录成功");
            response.put("token", token);
            if (user != null) {
                response.put("user", Map.of(
                        "userId", user.getId(),
                        "uid", user.getUid(),
                        "mobile", user.getMobile(),
                        "nickname", user.getNickname(),
                        "constellation", user.getConstellation(),
                        "starlight", user.getStarlight()
                ));
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error logging in user", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 验证Token（获取当前用户信息）
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String token) {
        try {
            logger.debug("Getting current user info from token");
            User user = currentUserProvider.getCurrentUser();
            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "message", "成功获取用户信息",
                    "data", Map.of(
                            "userId", user.getId(),
                            "uid", user.getUid(),
                            "mobile", user.getMobile(),
                            "nickname", user.getNickname(),
                            "constellation", user.getConstellation(),
                            "starlight", user.getStarlight()
                    )
            ));
        } catch (Exception e) {
            logger.error("Error getting current user", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * 登出（客户端实现，服务端只需删除token）
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String token) {
        try {
            logger.info("User logout");
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "登出成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error logging out user", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()
            ));
        }
    }
}

/**
 * 短信验证码请求DTO
 */
class SmsCodeRequest {
    private String mobile;

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
}

/**
 * 注册请求DTO
 */
class RegisterRequest {
    private String mobile;
    private String smsCode;
    private String nickname;
    private String constellation;

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getSmsCode() { return smsCode; }
    public void setSmsCode(String smsCode) { this.smsCode = smsCode; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getConstellation() { return constellation; }
    public void setConstellation(String constellation) { this.constellation = constellation; }
}

/**
 * 登录请求DTO
 */
class LoginRequest {
    private String mobile;
    private String smsCode;

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getSmsCode() { return smsCode; }
    public void setSmsCode(String smsCode) { this.smsCode = smsCode; }
}
