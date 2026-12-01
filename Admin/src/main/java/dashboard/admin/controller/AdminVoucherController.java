package dashboard.admin.controller;

import dashboard.admin.entity.Voucher;
import dashboard.admin.repository.VoucherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin/vouchers")
public class AdminVoucherController {

    @Autowired
    private VoucherRepository voucherRepository;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("vouchers", voucherRepository.findAllByOrderByIdDesc());
        return "admin/vouchers";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Voucher v = new Voucher();
        v.setDiscountType("FIXED");
        v.setDiscountValue(BigDecimal.valueOf(20000));
        v.setMinOrderValue(BigDecimal.ZERO);
        v.setUsageLimit(500);
        v.setActive(true);
        v.setExpiresAt(LocalDateTime.now().plusMonths(6));
        model.addAttribute("voucher", v);
        return "admin/voucher-form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Voucher voucher = voucherRepository.findById(id).orElse(null);
        if (voucher == null) {
            return "redirect:/admin/vouchers";
        }
        model.addAttribute("voucher", voucher);
        return "admin/voucher-form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("voucher") Voucher form) {
        String normalizedCode = form.getCode() != null ? form.getCode().trim().toUpperCase() : "";
        if (form.getId() != null) {
            Voucher existing = voucherRepository.findById(form.getId()).orElse(null);
            if (existing != null) {
                existing.setCode(normalizedCode);
                existing.setTitle(form.getTitle());
                existing.setDescription(form.getDescription());
                existing.setDiscountType(form.getDiscountType());
                existing.setDiscountValue(form.getDiscountValue() != null ? form.getDiscountValue() : BigDecimal.ZERO);
                existing.setMaxDiscountAmount(form.getMaxDiscountAmount());
                existing.setMinOrderValue(form.getMinOrderValue() != null ? form.getMinOrderValue() : BigDecimal.ZERO);
                existing.setUsageLimit(form.getUsageLimit() != null ? form.getUsageLimit() : 1000);
                existing.setActive(Boolean.TRUE.equals(form.getActive()));
                existing.setExpiresAt(form.getExpiresAt());
                voucherRepository.save(existing);
                return "redirect:/admin/vouchers";
            }
        }
        form.setCode(normalizedCode);
        if (form.getDiscountValue() == null) form.setDiscountValue(BigDecimal.ZERO);
        if (form.getMinOrderValue() == null) form.setMinOrderValue(BigDecimal.ZERO);
        if (form.getUsageLimit() == null) form.setUsageLimit(1000);
        if (form.getUsedCount() == null) form.setUsedCount(0);
        form.setActive(Boolean.TRUE.equals(form.getActive()));
        voucherRepository.save(form);
        return "redirect:/admin/vouchers";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id) {
        Voucher voucher = voucherRepository.findById(id).orElse(null);
        if (voucher != null) {
            voucher.setActive(!Boolean.TRUE.equals(voucher.getActive()));
            voucherRepository.save(voucher);
        }
        return "redirect:/admin/vouchers";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        voucherRepository.deleteById(id);
        return "redirect:/admin/vouchers";
    }
}
