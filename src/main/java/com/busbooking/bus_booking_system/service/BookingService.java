package com.busbooking.bus_booking_system.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 已弃用的预订服务 - Bus系统已移除
 * 保留此文件以避免破坏其他引用
 */
@Service
@Deprecated
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    public BookingService() {
        logger.warn("BookingService is deprecated and no longer maintained");
    }
}

