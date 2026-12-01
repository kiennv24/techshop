package backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {
    private Long id;
    private Double totalPrice;
    private Double shippingFee;
    private Double discountAmount;
    private String voucherCode;
    private String note;
    private String phoneNumber;
    private String status;
    private String shippingAddress;
    private String paymentMethod;
    private String paymentStatus;
    private String createdAt;
    private String vietQrUrl;
    private String bankId;
    private String bankAccountNo;
    private String bankAccountName;
    private String transferContent;
    
    private List<OrderItemResponse> items;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderItemResponse {
        private Long productId;
        private String productName;
        private Integer quantity;
        private double price;
        private String productImage;
    }
}