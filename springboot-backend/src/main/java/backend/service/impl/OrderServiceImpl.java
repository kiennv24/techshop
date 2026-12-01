package backend.service.impl;

import backend.dto.request.CartItemRequest;
import backend.dto.request.OrderRequest;
import backend.dto.response.OrderResponse;
import backend.entity.Order;
import backend.entity.OrderItem;
import backend.entity.Product;
import backend.entity.User;
import backend.entity.Voucher;
import backend.exception.ResourceNotFoundException;
import backend.repository.CartRepository;
import backend.repository.OrderItemRepository;
import backend.repository.OrderRepository;
import backend.repository.ProductRepository;
import backend.repository.UserRepository;
import backend.repository.VoucherRepository;
import backend.services.NotificationService;
import backend.services.OrderService;
import backend.until.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private static final BigDecimal DEFAULT_SHIPPING_FEE = BigDecimal.valueOf(30000);

    @Value("${app.vietqr.bankId:MB}")
    private String vietQrBankId;

    @Value("${app.vietqr.accountNo:0987654321}")
    private String vietQrAccountNo;

    @Value("${app.vietqr.accountName:TECHSHOP STORE}")
    private String vietQrAccountName;

    @Value("${app.vietqr.template:compact2}")
    private String vietQrTemplate;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private VoucherRepository voucherRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private SecurityUtils securityUtils;

    @Override
    @Transactional
    public OrderResponse createOrder(Long userId, OrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ít nhất một sản phẩm để đặt hàng");
        }

        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(request.getShippingAddress());
        order.setPhoneNumber(request.getPhoneNumber());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentStatus("UNPAID");
        order.setNote(request.getNote());
        order.setStatus("pending");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        List<Long> productIdsToClear = new ArrayList<>();

        for (CartItemRequest itemReq : request.getItems()) {
            if (itemReq.getQuantity() <= 0) {
                throw new RuntimeException("Số lượng sản phẩm không hợp lệ");
            }
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + itemReq.getProductId()));

            int currentStock = product.getStock() != null ? product.getStock() : 0;
            if (currentStock < itemReq.getQuantity()) {
                throw new RuntimeException("Sản phẩm \"" + product.getName() + "\" chỉ còn " + currentStock + " sản phẩm");
            }

            // Đặt hàng (PENDING) -> trừ tồn kho
            product.setStock(currentStock - itemReq.getQuantity());
            productRepository.save(product);

            BigDecimal basePrice = product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO;
            int discountPct = product.getDiscount() != null ? Math.max(0, Math.min(99, product.getDiscount())) : 0;
            BigDecimal effectiveUnitPrice = discountPct > 0
                    ? basePrice.multiply(BigDecimal.valueOf(100 - discountPct)).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                    : basePrice;

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(itemReq.getQuantity());
            item.setPrice(effectiveUnitPrice);
            item.setCreatedAt(LocalDateTime.now());

            orderItems.add(item);

            BigDecimal itemTotal = effectiveUnitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            subtotal = subtotal.add(itemTotal);

            productIdsToClear.add(product.getId());
        }

        BigDecimal shippingFee = subtotal.compareTo(BigDecimal.ZERO) > 0 ? DEFAULT_SHIPPING_FEE : BigDecimal.ZERO;
        BigDecimal voucherDiscount = BigDecimal.ZERO;
        String appliedCode = null;

        if (request.getVoucherCode() != null && !request.getVoucherCode().trim().isEmpty()) {
            String code = request.getVoucherCode().trim().toUpperCase();
            Voucher voucher = voucherRepository.findByCodeIgnoreCase(code)
                    .orElseThrow(() -> new RuntimeException("Mã giảm giá \"" + code + "\" không tồn tại"));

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
                throw new RuntimeException("Đơn hàng chưa đạt giá trị tối thiểu cho mã " + voucher.getCode());
            }

            if ("FREESHIP".equalsIgnoreCase(voucher.getDiscountType())) {
                shippingFee = BigDecimal.ZERO;
            } else if ("FIXED".equalsIgnoreCase(voucher.getDiscountType())) {
                voucherDiscount = voucher.getDiscountValue();
            } else if ("PERCENT".equalsIgnoreCase(voucher.getDiscountType())) {
                BigDecimal pctDiscount = subtotal.multiply(voucher.getDiscountValue())
                        .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
                voucherDiscount = voucher.getMaxDiscountAmount() != null
                        ? pctDiscount.min(voucher.getMaxDiscountAmount())
                        : pctDiscount;
            }

            voucher.setUsedCount((voucher.getUsedCount() != null ? voucher.getUsedCount() : 0) + 1);
            voucherRepository.save(voucher);
            appliedCode = voucher.getCode();
        }

        BigDecimal totalPrice = subtotal.subtract(voucherDiscount).max(BigDecimal.ZERO).add(shippingFee);
        order.setShippingFee(shippingFee);
        order.setDiscountAmount(voucherDiscount);
        order.setVoucherCode(appliedCode);
        order.setTotalPrice(totalPrice);
        order.setOrderItems(orderItems);

        order = orderRepository.save(order);

        if (!productIdsToClear.isEmpty()) {
            cartRepository.deleteByUser_IdAndProduct_IdIn(userId, productIdsToClear);
        }

        try {
            notificationService.createNotification(
                    userId,
                    "Đặt hàng thành công!",
                    "Đơn hàng #" + order.getId() + " trị giá " + String.format("%,.0f", totalPrice) + "đ đã được tiếp nhận và đang chờ xác nhận."
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        return convertToResponse(order);
    }

    @Override
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (order.getUser() != null) {
            securityUtils.verifyUserAccess(order.getUser().getId());
        }
        return convertToResponse(order);
    }

    @Override
    public List<OrderResponse> getUserOrders(Long userId) {
        List<Order> orders = orderRepository.findByUser_IdOrderByCreatedAtDesc(userId);
        return orders.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    public List<OrderResponse> getUserOrdersByStatus(Long userId, String status) {
        List<Order> orders = orderRepository.findByUserIdAndStatusIgnoreCaseOrderByCreatedAtDesc(userId, status);
        return orders.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    public Page<OrderResponse> getUserOrdersPaginated(Long userId, Pageable pageable) {
        Page<Order> orders = orderRepository.findByUser_Id(userId, pageable);
        return orders.map(this::convertToResponse);
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (order.getUser() != null) {
            securityUtils.verifyUserAccess(order.getUser().getId());
        }
        String oldStatus = order.getStatus() != null ? order.getStatus().toLowerCase() : "";
        String newStatus = status != null ? status.trim().toLowerCase() : "";

        if (!securityUtils.isAdmin()) {
            if (!"cancelled".equals(newStatus)) {
                throw new AccessDeniedException("Bạn chỉ có quyền hủy đơn hàng");
            }
            if (!"pending".equals(oldStatus)) {
                throw new RuntimeException("Chỉ có thể hủy đơn hàng đang ở trạng thái chờ xác nhận");
            }
        }
        if ("delivered".equals(oldStatus) && "cancelled".equals(newStatus)) {
            throw new RuntimeException("Không thể hủy đơn hàng đã giao thành công");
        }

        // Hủy đơn -> hoàn tồn kho
        if ("cancelled".equals(newStatus) && !"cancelled".equals(oldStatus) && order.getOrderItems() != null) {
            for (OrderItem item : order.getOrderItems()) {
                Product p = item.getProduct();
                if (p != null) {
                    int stock = p.getStock() != null ? p.getStock() : 0;
                    p.setStock(stock + item.getQuantity());
                    productRepository.save(p);
                }
            }
        }

        // Giao thành công (DELIVERED) -> cộng lượt bán
        if ("delivered".equals(newStatus) && !"delivered".equals(oldStatus) && order.getOrderItems() != null) {
            for (OrderItem item : order.getOrderItems()) {
                Product p = item.getProduct();
                if (p != null) {
                    int sold = p.getSold() != null ? p.getSold() : 0;
                    p.setSold(sold + item.getQuantity());
                    productRepository.save(p);
                }
            }
        }

        order.setStatus(newStatus);
        if ("delivered".equals(newStatus) && "COD".equalsIgnoreCase(order.getPaymentMethod())) {
            order.setPaymentStatus("PAID");
        }
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        if (order.getUser() != null && !newStatus.equals(oldStatus)) {
            String title = switch (newStatus) {
                case "confirmed" -> "Đơn hàng #" + order.getId() + " đã được xác nhận";
                case "shipping" -> "Đơn hàng #" + order.getId() + " đang trên đường giao";
                case "delivered" -> "Đơn hàng #" + order.getId() + " đã giao thành công";
                case "cancelled" -> "Đơn hàng #" + order.getId() + " đã được hủy";
                default -> "Cập nhật đơn hàng #" + order.getId();
            };
            String message = switch (newStatus) {
                case "confirmed" -> "Cửa hàng đang chuẩn bị đơn hàng #" + order.getId() + ".";
                case "shipping" -> "Đơn hàng #" + order.getId() + " đang được giao tới địa chỉ của bạn.";
                case "delivered" -> "Đơn hàng #" + order.getId() + " đã giao thành công. Bạn có thể đánh giá sản phẩm trong mục Đơn hàng.";
                case "cancelled" -> "Đơn hàng #" + order.getId() + " đã được hủy.";
                default -> "Trạng thái đơn hàng đã chuyển sang: " + newStatus;
            };
            try {
                notificationService.createNotification(order.getUser().getId(), title, message);
            } catch (Exception ignored) {}
        }
    }

    @Override
    @Transactional
    public void confirmTransferByCustomer(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (order.getUser() != null) {
            securityUtils.verifyUserAccess(order.getUser().getId());
        }
        if ("cancelled".equalsIgnoreCase(order.getStatus())) {
            throw new RuntimeException("Đơn hàng đã bị hủy");
        }
        if ("PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            return;
        }
        order.setPaymentStatus("PENDING_CONFIRM");
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        if (order.getUser() != null) {
            try {
                notificationService.createNotification(
                        order.getUser().getId(),
                        "Đã ghi nhận chuyển khoản đơn #" + order.getId(),
                        "Yêu cầu xác nhận thanh toán VietQR cho đơn hàng #" + order.getId() + " đang được cửa hàng kiểm tra."
                );
            } catch (Exception ignored) {}
        }
    }

    private OrderResponse convertToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());

        long amountLong = order.getTotalPrice() != null ? order.getTotalPrice().longValue() : 0L;
        if (order.getTotalPrice() != null) {
            response.setTotalPrice(order.getTotalPrice().doubleValue());
        }
        response.setShippingFee(order.getShippingFee() != null ? order.getShippingFee().doubleValue() : 0.0);
        response.setDiscountAmount(order.getDiscountAmount() != null ? order.getDiscountAmount().doubleValue() : 0.0);
        response.setVoucherCode(order.getVoucherCode());
        response.setNote(order.getNote());
        response.setPhoneNumber(order.getPhoneNumber());
        response.setStatus(order.getStatus());
        response.setShippingAddress(order.getShippingAddress());
        response.setPaymentMethod(order.getPaymentMethod());
        response.setPaymentStatus(order.getPaymentStatus() != null ? order.getPaymentStatus() : "UNPAID");

        if (order.getCreatedAt() != null) {
            response.setCreatedAt(order.getCreatedAt().toString());
        }

        // Tích hợp VietQR động cho phương thức chuyển khoản
        String pm = order.getPaymentMethod() != null ? order.getPaymentMethod().trim().toUpperCase() : "COD";
        if (!"COD".equals(pm) && amountLong > 0) {
            String content = "TECHSHOP DON " + order.getId();
            String encodedInfo = URLEncoder.encode(content, StandardCharsets.UTF_8);
            String encodedName = URLEncoder.encode(vietQrAccountName, StandardCharsets.UTF_8);
            String qrUrl = String.format(
                    "https://img.vietqr.io/image/%s-%s-%s.png?amount=%d&addInfo=%s&accountName=%s",
                    vietQrBankId, vietQrAccountNo, vietQrTemplate, amountLong, encodedInfo, encodedName
            );
            response.setVietQrUrl(qrUrl);
            response.setBankId(vietQrBankId);
            response.setBankAccountNo(vietQrAccountNo);
            response.setBankAccountName(vietQrAccountName);
            response.setTransferContent(content);
        }

        if (order.getOrderItems() != null) {
            List<OrderResponse.OrderItemResponse> items = order.getOrderItems().stream()
                    .map(item -> {
                        double itemPrice = (item.getPrice() != null) ? item.getPrice().doubleValue() : 0.0;
                        String imgName = (item.getProduct() != null) ? item.getProduct().getImage() : "";
                        Long prodId = (item.getProduct() != null) ? item.getProduct().getId() : 0L;
                        String prodName = (item.getProduct() != null) ? item.getProduct().getName() : "Sản phẩm";

                        return new OrderResponse.OrderItemResponse(
                                prodId,
                                prodName,
                                item.getQuantity(),
                                itemPrice,
                                imgName
                        );
                    }).collect(Collectors.toList());
            response.setItems(items);
        }

        return response;
    }
}
