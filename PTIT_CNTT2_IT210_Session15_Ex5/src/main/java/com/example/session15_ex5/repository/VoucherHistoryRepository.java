package com.example.session15_ex5.repository;

import com.example.session15_ex5.entity.VoucherHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoucherHistoryRepository extends JpaRepository<VoucherHistory, Long> {
    boolean existsByUserIdAndVoucherId(Long userId, Long voucherId);
}