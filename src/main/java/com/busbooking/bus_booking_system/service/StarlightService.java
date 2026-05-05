package com.busbooking.bus_booking_system.service;

import com.busbooking.bus_booking_system.entity.StarlightTransaction;
import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.repository.StarlightTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StarlightService {

    private final UserService userService;
    private final StarlightTransactionRepository transactionRepository;

    public StarlightService(UserService userService, StarlightTransactionRepository transactionRepository) {
        this.userService = userService;
        this.transactionRepository = transactionRepository;
    }

    public User award(Long userId, int amount, String bizType, String bizRef, String remark) {
        if (amount <= 0) {
            throw new RuntimeException("奖励星光值必须大于0");
        }
        User updated = userService.addStarlight(userId, amount);
        saveTxn(updated.getId(), amount, updated.getStarlight(), bizType, bizRef, remark);
        return updated;
    }

    public User consume(Long userId, int amount, String bizType, String bizRef, String remark) {
        if (amount <= 0) {
            throw new RuntimeException("消费星光值必须大于0");
        }
        User updated = userService.deductStarlight(userId, amount);
        saveTxn(updated.getId(), -amount, updated.getStarlight(), bizType, bizRef, remark);
        return updated;
    }

    public List<StarlightTransaction> recentTransactions(Long userId) {
        return transactionRepository.findTop20ByUserIdOrderByCreatedAtDesc(userId);
    }

    private void saveTxn(Long userId, int change, int balanceAfter, String bizType, String bizRef, String remark) {
        StarlightTransaction txn = StarlightTransaction.builder()
                .userId(userId)
                .changeAmount(change)
                .balanceAfter(balanceAfter)
                .bizType(bizType)
                .bizRef(bizRef)
                .remark(remark)
                .build();
        transactionRepository.save(txn);
    }
}

