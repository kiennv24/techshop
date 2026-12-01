package backend.repository;
import backend.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrder_Id(Long orderId);
    List<OrderItem> findByProductId(Long productId);
    boolean existsByOrder_User_IdAndProduct_IdAndOrder_StatusIgnoreCase(Long userId, Long productId, String status);

    @Query("SELECT oi.product.id, COALESCE(SUM(oi.quantity), 0) " +
           "FROM OrderItem oi " +
           "WHERE oi.product.id IN :productIds AND LOWER(oi.order.status) = 'delivered' " +
           "GROUP BY oi.product.id")
    List<Object[]> sumDeliveredQuantityByProductIds(@Param("productIds") List<Long> productIds);
}
