package com.busbooking.bus_booking_system.repository;

import com.busbooking.bus_booking_system.entity.StarlightTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StarlightTransactionRepository extends JpaRepository<StarlightTransaction, Long> {

    List<StarlightTransaction> findTop20ByUserIdOrderByCreatedAtDesc(Long userId);
}

