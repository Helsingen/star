package com.busbooking.bus_booking_system.service;

import com.busbooking.bus_booking_system.entity.StarlightTransaction;
import com.busbooking.bus_booking_system.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class RechargeService {

    private static final int STARLIGHT_PER_YUAN = 10;

    private final StarlightService starlightService;

    public RechargeService(StarlightService starlightService) {
        this.starlightService = starlightService;
    }

    public RechargeResult recharge(User user, int amountYuan) {
        if (amountYuan <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        int starlight = amountYuan * STARLIGHT_PER_YUAN;
        String bizRef = "RCH-" + UUID.randomUUID();
        User updated = starlightService.award(user.getId(), starlight, "RECHARGE", bizRef, "充值获得星光值");
        return new RechargeResult(amountYuan, starlight, updated.getStarlight(), bizRef);
    }

    public List<StarlightTransaction> recentRecords(Long userId) {
        return starlightService.recentTransactions(userId);
    }

    public record RechargeResult(int amountYuan, int starlightAdded, int currentBalance, String orderNo) {
    }
}

