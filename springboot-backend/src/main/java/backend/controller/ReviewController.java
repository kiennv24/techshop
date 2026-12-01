package backend.controller;

import backend.entity.Product;
import backend.entity.Review;
import backend.repository.OrderItemRepository;
import backend.repository.ProductRepository;
import backend.repository.ReviewRepository;
import backend.until.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SecurityUtils securityUtils;

    @GetMapping("/product/{productId}")
    public ResponseEntity<Map<String, Object>> getProductReviews(@PathVariable Long productId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Review> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
            response.put("success", true);
            response.put("message", "Tải đánh giá thành công");
            response.put("data", reviews);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/can-review")
    public ResponseEntity<Map<String, Object>> canReview(
            @RequestParam Long userId,
            @RequestParam Long productId) {
        securityUtils.verifyUserAccess(userId);
        Map<String, Object> response = new HashMap<>();
        boolean eligible = orderItemRepository.existsByOrder_User_IdAndProduct_IdAndOrder_StatusIgnoreCase(
                userId, productId, "delivered");
        response.put("success", true);
        response.put("data", eligible);
        response.put("message", eligible ? "Đủ điều kiện đánh giá" : "Chỉ khách hàng đã nhận hàng mới được đánh giá");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/add")
    @Transactional
    public ResponseEntity<Map<String, Object>> addReview(@RequestBody Review review) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (review.getUserId() == null || review.getProductId() == null) {
                response.put("success", false);
                response.put("message", "Thiếu thông tin người dùng hoặc sản phẩm");
                return ResponseEntity.badRequest().body(response);
            }
            securityUtils.verifyUserAccess(review.getUserId());

            boolean hasDeliveredOrder = orderItemRepository.existsByOrder_User_IdAndProduct_IdAndOrder_StatusIgnoreCase(
                    review.getUserId(), review.getProductId(), "delivered");
            if (!hasDeliveredOrder) {
                response.put("success", false);
                response.put("message", "Bạn chỉ có thể đánh giá sau khi đơn hàng chứa sản phẩm này đã giao thành công");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            if (review.getRating() < 1 || review.getRating() > 5) {
                response.put("success", false);
                response.put("message", "Số sao đánh giá phải từ 1 đến 5");
                return ResponseEntity.badRequest().body(response);
            }
            if (review.getComment() == null || review.getComment().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Vui lòng nhập nội dung đánh giá");
                return ResponseEntity.badRequest().body(response);
            }

            review.setComment(review.getComment().trim());
            if (review.getCreatedAt() == null) {
                review.setCreatedAt(LocalDateTime.now());
            }
            Review savedReview = reviewRepository.save(review);

            // Cập nhật lại điểm sao trung bình trên bảng products
            List<Review> allReviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(review.getProductId());
            double avg = allReviews.stream().mapToInt(Review::getRating).average().orElse(5.0);
            float roundedAvg = (float) (Math.round(avg * 10.0) / 10.0);
            Product product = productRepository.findById(review.getProductId()).orElse(null);
            if (product != null) {
                product.setRating(roundedAvg);
                productRepository.save(product);
            }

            response.put("success", true);
            response.put("message", "Gửi đánh giá thành công!");
            response.put("data", savedReview);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Lỗi: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
