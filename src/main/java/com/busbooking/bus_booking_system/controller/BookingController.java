package com.busbooking.bus_booking_system.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 已弃用的预订控制器 - Bus系统已移除
 * 保留此文件以避免破坏其他引用
 */
@RestController
@RequestMapping("/api/bookings")
@Deprecated
public class BookingController {

    private static final Logger logger = LoggerFactory.getLogger(BookingController.class);

    public BookingController() {
        logger.warn("BookingController is deprecated and no longer maintained");
    }

    /**
     * 返回已弃用的错误消息
     */
    public ResponseEntity<?> deprecatedEndpoint() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 410);
        response.put("message", "本功能已弃用，Bus预订系统已移除");
        return ResponseEntity.status(410).body(response);
    }
}

