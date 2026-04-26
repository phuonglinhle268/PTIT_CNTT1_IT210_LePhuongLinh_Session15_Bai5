package org.example.java_web_session15_bai5.service;

import lombok.RequiredArgsConstructor;
import org.example.java_web_session15_bai5.model.UserVoucher;
import org.example.java_web_session15_bai5.model.Voucher;
import org.example.java_web_session15_bai5.model.VoucherStatus;
import org.example.java_web_session15_bai5.repository.UserVoucherRepository;
import org.example.java_web_session15_bai5.repository.VoucherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VoucherService {

    private final VoucherRepository voucherRepository;
    private final UserVoucherRepository userVoucherRepository;

    @Transactional
    public void applyVoucher(Long userId, String code) {

        Voucher voucher = voucherRepository.findByCodeForUpdate(code)
                .orElseThrow(() -> new RuntimeException("Voucher không tồn tại"));

        // Bẫy 1: inactive
        if (voucher.getStatus() != VoucherStatus.ACTIVE) {
            throw new RuntimeException("Voucher đã bị vô hiệu hóa");
        }

        // Bẫy 2: hết hạn
        if (voucher.getExpiredAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Voucher đã hết hạn");
        }

        // Bẫy 3: hết lượt
        if (voucher.getQuantity() <= 0) {
            throw new RuntimeException("Voucher đã hết lượt sử dụng");
        }

        // Bẫy 4: user đã dùng
        if (userVoucherRepository.existsByUserIdAndVoucherId(userId, voucher.getId())) {
            throw new RuntimeException("Voucher đã được sử dụng");
        }

        voucher.setQuantity(voucher.getQuantity() - 1);

        // Lưu lịch sử
        UserVoucher uv = new UserVoucher();
        uv.setUserId(userId);
        uv.setVoucherId(voucher.getId());
        uv.setUsedAt(LocalDateTime.now());

        userVoucherRepository.save(uv);
    }
}
