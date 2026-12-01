package dashboard.admin.controller;

import dashboard.admin.entity.Order;
import dashboard.admin.entity.OrderItem;
import dashboard.admin.entity.Product;
import dashboard.admin.repository.OrderRepository;
import dashboard.admin.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    public String list(Model model) {
        var orders = orderRepository.findAll().stream()
                .sorted((a, b) -> Long.compare(b.getId(), a.getId()))
                .toList();
        model.addAttribute("orders", orders);
        return "admin/orders";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            return "redirect:/admin/orders"; 
        }
        model.addAttribute("order", order);
        return "admin/order-detail"; 
    }

    // ĐÃ THÊM: Hàm xử lý thay đổi trạng thái nhanh trực tiếp từ ô select-option của trang order-detail.html
    @PostMapping("/{id}/update-status")
    @Transactional
    public String updateStatus(@PathVariable Long id, @RequestParam("status") String status) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            applyOrderStatusChange(order, status);
            orderRepository.save(order);
        }
        return "redirect:/admin/orders/" + id; // Cập nhật xong tự động quay lại chính trang chi tiết đơn hàng đó
    }

    @PostMapping("/{id}/confirm-payment")
    @Transactional
    public String confirmPayment(@PathVariable Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null && !"cancelled".equalsIgnoreCase(order.getStatus())) {
            order.setPaymentStatus("PAID");
            if ("pending".equalsIgnoreCase(order.getStatus())) {
                order.setStatus("confirmed");
            }
            orderRepository.save(order);
        }
        return "redirect:/admin/orders/" + id;
    }

    private void applyOrderStatusChange(Order order, String newStatus) {
        if (newStatus == null || newStatus.isBlank()) {
            return;
        }
        String oldStatus = order.getStatus() == null ? "pending" : order.getStatus().trim().toLowerCase();
        String normalizedNew = newStatus.trim().toLowerCase();

        if (!oldStatus.equals(normalizedNew) && order.getOrderItems() != null) {
            if ("cancelled".equals(normalizedNew) && !"cancelled".equals(oldStatus)) {
                adjustProductCounters(order, true, false);
            } else if ("cancelled".equals(oldStatus) && !"cancelled".equals(normalizedNew)) {
                adjustProductCounters(order, false, false);
            }

            if ("delivered".equals(normalizedNew) && !"delivered".equals(oldStatus)) {
                adjustProductCounters(order, false, true);
                if ("COD".equalsIgnoreCase(order.getPaymentMethod())) {
                    order.setPaymentStatus("PAID");
                }
            }
        }
        order.setStatus(normalizedNew);
    }

    private void adjustProductCounters(Order order, boolean restoreStock, boolean incrementSold) {
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            int qty = item.getQuantity() != null ? item.getQuantity() : 0;
            if (product == null || qty <= 0) {
                continue;
            }
            if (incrementSold) {
                int currentSold = product.getSold() != null ? product.getSold() : 0;
                product.setSold(currentSold + qty);
            } else {
                int currentStock = product.getStock() != null ? product.getStock() : 0;
                int updatedStock = restoreStock ? currentStock + qty : Math.max(0, currentStock - qty);
                product.setStock(updatedStock);
            }
            productRepository.save(product);
        }
    }
}