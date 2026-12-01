package backend.repository;

import backend.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductIdOrderByCreatedAtDesc(Long productId);

    @Query("SELECT r.productId, AVG(r.rating), COUNT(r) " +
           "FROM Review r " +
           "WHERE r.productId IN :productIds " +
           "GROUP BY r.productId")
    List<Object[]> getReviewStatsByProductIds(@Param("productIds") List<Long> productIds);
}