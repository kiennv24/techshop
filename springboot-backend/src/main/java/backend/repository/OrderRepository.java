package backend.repository;
import backend.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser_Id(Long userId);
    List<Order> findByUser_IdOrderByCreatedAtDesc(Long userId);
    Page<Order> findByUser_Id(Long userId, Pageable pageable);
    List<Order> findByUserIdAndStatusIgnoreCaseOrderByCreatedAtDesc(Long userId, String status);
}
