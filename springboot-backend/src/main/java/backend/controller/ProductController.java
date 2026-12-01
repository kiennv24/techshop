package backend.controller;

import backend.dto.request.ProductRequest;
import backend.dto.response.ApiResponse;
import backend.dto.response.ProductResponse;
import backend.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@CrossOrigin(origins = "*")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "60") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "false") boolean discountedOnly,
            @RequestParam(defaultValue = "popular") String sort) {

        Sort springSort = resolveSort(sort);
        Pageable pageable = PageRequest.of(page, size, springSort);
        boolean hasFilter = (categoryId != null && categoryId > 0)
                || (keyword != null && !keyword.trim().isEmpty())
                || discountedOnly;

        Page<ProductResponse> products = hasFilter
                ? productService.filterProducts(categoryId, keyword, discountedOnly, pageable)
                : productService.getAllProducts(pageable);

        return ResponseEntity.ok(new ApiResponse<>(true, "Products retrieved successfully", products));
    }

    private Sort resolveSort(String sort) {
        if (sort == null) return Sort.by(Sort.Direction.DESC, "id");
        return switch (sort.toLowerCase()) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
            case "discount" -> Sort.by(Sort.Direction.DESC, "discount");
            case "best_selling" -> Sort.by(Sort.Direction.DESC, "sold");
            default -> Sort.by(Sort.Direction.ASC, "id");
        };
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Product retrieved successfully", product));
    }
    
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductResponse> products = productService.getProductsByCategoryId(categoryId, pageable);
        
        return ResponseEntity.ok(new ApiResponse<>(true, "Tải danh sách sản phẩm theo danh mục thành công", products));
    }
    
   
   
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        
        // 1. Khởi tạo đối tượng phân trang tự động
        Pageable pageable = PageRequest.of(page, size);
        
        // 2. Gọi xuống Service nâng cấp (truyền keyword vào vị trí tham số name)
        Page<ProductResponse> products = productService.searchProducts(keyword, pageable);
        
        // 3. Trả về cấu trúc Page đồng bộ với Android Home
        return ResponseEntity.ok(new ApiResponse<>(true, "Products found successfully", products));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@RequestBody ProductRequest request) {
        ProductResponse product = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Product created successfully", product));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequest request) {
        ProductResponse product = productService.updateProduct(id, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Product updated successfully", product));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Product deleted successfully"));
    }
}