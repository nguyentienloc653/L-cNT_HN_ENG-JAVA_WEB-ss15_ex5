package com.example.session15_ex5.service;

import com.example.session15_ex5.entity.*;
import com.example.session15_ex5.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class VoucherService {
    @Autowired
    private VoucherRepository voucherRepository;
    @Autowired
    private VoucherHistoryRepository historyRepository;
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public void applyVoucher(Long userId, String voucherCode) {
        Voucher voucher = voucherRepository.findByCodeWithLock(voucherCode)
                .orElseThrow(() -> new RuntimeException("Mã giảm giá không tồn tại"));

        if (!"ACTIVE".equals(voucher.getStatus())) {
            throw new RuntimeException("Mã giảm giá đã bị vô hiệu hóa");
        }

        if (voucher.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã giảm giá đã hết hạn sử dụng");
        }

        if (voucher.getUsageLimit() <= 0) {
            throw new RuntimeException("Mã giảm giá đã hết lượt sử dụng");
        }

        if (historyRepository.existsByUserIdAndVoucherId(userId, voucher.getId())) {
            throw new RuntimeException("Bạn đã sử date dụng mã này rồi");
        }

        User user = userRepository.findById(userId).get();

        voucher.setUsageLimit(voucher.getUsageLimit() - 1);
        voucherRepository.save(voucher);

        VoucherHistory history = VoucherHistory.builder()
                .user(user)
                .voucher(voucher)
                .usedAt(LocalDateTime.now())
                .build();
        historyRepository.save(history);
    }
}