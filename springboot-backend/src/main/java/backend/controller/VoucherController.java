package backend.controller;

import backend.dto.response.ApiResponse;
import backend.entity.Voucher;
import backend.repository.VoucherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/vouchers")
@CrossOrigin(origins = "*")
public class VoucherController {

    @Autowired
    private VoucherRepository voucherRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Voucher>>> getActiveVouchers() {
        LocalDateTime now = LocalDateTime.now();
        List<Voucher> valid = voucherRepository.findByActiveTrueOrderByIdAsc().stream()
                .filter(v -> v.getExpiresAt() == null || v.getExpiresAt().isAfter(now))
                .filter(v -> v.getUsageLimit() == null || v.getUsedCount() == null || v.getUsedCount() < v.getUsageLimit())
                .toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Tải danh sách voucher thành công", valid));
    }

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateVoucher(
            @RequestParam String code,
            @RequestParam(defaultValue = "0") BigDecimal subtotal) {
        Voucher voucher = voucherRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new RuntimeException("Mã giảm giá không tồn tại"));

        if (!Boolean.TRUE.equals(voucher.getActive())) {
            throw new RuntimeException("Mã giảm giá đã ngừng hoạt động");
        }
        if (voucher.getExpiresAt() != null && voucher.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã giảm giá đã hết hạn");
        }
        if (voucher.getUsageLimit() != null && voucher.getUsedCount() != null
                && voucher.getUsedCount() >= voucher.getUsageLimit()) {
            throw new RuntimeException("Mã giảm giá đã hết lượt sử dụng");
        }
        if (voucher.getMinOrderValue() != null && subtotal.compareTo(voucher.getMinOrderValue()) < 0) {
            throw new RuntimeException("Đơn hàng chưa đạt giá trị tối thiểu để áp dụng mã này");
        }

        BigDecimal discount = BigDecimal.ZERO;
        if ("FIXED".equalsIgnoreCase(voucher.getDiscountType())) {
            discount = voucher.getDiscountValue();
        } else if ("PERCENT".equalsIgnoreCase(voucher.getDiscountType())) {
            discount = subtotal.multiply(voucher.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
            if (voucher.getMaxDiscountAmount() != null) {
                discount = discount.min(voucher.getMaxDiscountAmount());
            }
        } else if ("FREESHIP".equalsIgnoreCase(voucher.getDiscountType())) {
            discount = voucher.getDiscountValue();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("voucher", voucher);
        result.put("discountAmount", discount.doubleValue());
        return ResponseEntity.ok(new ApiResponse<>(true, "Áp dụng mã thành công", result));
    }
}
