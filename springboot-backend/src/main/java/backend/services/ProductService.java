package backend.services;

import backend.dto.request.ProductRequest;
import backend.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    Page<ProductResponse> getAllProducts(Pageable pageable);

    ProductResponse getProductById(Long id);

    Page<ProductResponse> getProductsByCategoryId(Long categoryId, Pageable pageable);

    Page<ProductResponse> searchProducts(String name, Pageable pageable);

    Page<ProductResponse> filterProducts(Long categoryId, String keyword, boolean discountedOnly, Pageable pageable);

    ProductResponse createProduct(ProductRequest request);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);
}