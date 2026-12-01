package backend.service.impl;

import backend.dto.request.ProductRequest;
import backend.dto.response.ProductResponse;
import backend.dto.response.CategoryResponse;
import backend.entity.Category;
import backend.entity.Product;
import backend.entity.OrderItem;
import backend.entity.Review;
import backend.exception.ResourceNotFoundException;
import backend.repository.CategoryRepository;
import backend.repository.ProductRepository;
import backend.repository.OrderItemRepository;
import backend.repository.ReviewRepository;
import backend.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Override
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        Page<Product> products = productRepository.findAll(pageable);
        return mapProductPage(products);
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return mapProductList(Collections.singletonList(product)).get(0);
    }

    @Override
    public Page<ProductResponse> searchProducts(String name, Pageable pageable) {
        Page<Product> products = productRepository.findByNameContainingIgnoreCase(name, pageable);
        return mapProductPage(products);
    }

    @Override
    public Page<ProductResponse> filterProducts(Long categoryId, String keyword, boolean discountedOnly, Pageable pageable) {
        String normalizedKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        Page<Product> products = productRepository.searchAndFilterProducts(categoryId, normalizedKeyword, discountedOnly, pageable);
        return mapProductPage(products);
    }

    @Override
    public ProductResponse createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Product product = new Product();
        product.setCategory(category);
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setDiscount(request.getDiscount() != null ? request.getDiscount() : 0);
        product.setStock(request.getStock() != null ? request.getStock() : 100);
        product.setImage(request.getImage());
        product.setShopName(request.getShopName());
        product.setEta(request.getEta());
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        product = productRepository.save(product);
        return convertToResponse(product, 0, 5.0f, 0L);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        product.setCategory(category);
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setDiscount(request.getDiscount() != null ? request.getDiscount() : 0);
        product.setStock(request.getStock() != null ? request.getStock() : 100);
        product.setImage(request.getImage());
        product.setShopName(request.getShopName());
        product.setEta(request.getEta());
        product.setUpdatedAt(LocalDateTime.now());

        product = productRepository.save(product);
        return mapProductList(Collections.singletonList(product)).get(0);
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        productRepository.delete(product);
    }

    @Override
    public Page<ProductResponse> getProductsByCategoryId(Long categoryId, Pageable pageable) {
        Page<Product> products = productRepository.findByCategoryId(categoryId, pageable);
        return mapProductPage(products);
    }

    private Page<ProductResponse> mapProductPage(Page<Product> productPage) {
        List<Product> content = productPage.getContent();
        if (content.isEmpty()) {
            return productPage.map(p -> convertToResponse(p, 0, 5.0f, 0L));
        }

        Map<Long, Integer> soldMap = fetchSoldMap(content);
        Map<Long, double[]> reviewStatsMap = fetchReviewStatsMap(content);

        return productPage.map(product -> {
            int sold = soldMap.getOrDefault(product.getId(), 0);
            double[] stats = reviewStatsMap.get(product.getId());
            float rating = stats != null ? (float) (Math.round(stats[0] * 10.0) / 10.0) : 5.0f;
            long reviewCount = stats != null ? (long) stats[1] : 0L;
            return convertToResponse(product, sold, rating, reviewCount);
        });
    }

    public List<ProductResponse> mapProductList(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, Integer> soldMap = fetchSoldMap(products);
        Map<Long, double[]> reviewStatsMap = fetchReviewStatsMap(products);

        return products.stream().map(product -> {
            int sold = soldMap.getOrDefault(product.getId(), 0);
            double[] stats = reviewStatsMap.get(product.getId());
            float rating = stats != null ? (float) (Math.round(stats[0] * 10.0) / 10.0) : 5.0f;
            long reviewCount = stats != null ? (long) stats[1] : 0L;
            return convertToResponse(product, sold, rating, reviewCount);
        }).toList();
    }

    private Map<Long, Integer> fetchSoldMap(List<Product> products) {
        Map<Long, Integer> soldMap = new HashMap<>();
        if (orderItemRepository == null) return soldMap;

        List<Long> ids = products.stream().map(Product::getId).toList();
        List<Object[]> rows = orderItemRepository.sumDeliveredQuantityByProductIds(ids);
        if (rows != null) {
            for (Object[] row : rows) {
                Long productId = ((Number) row[0]).longValue();
                int qty = ((Number) row[1]).intValue();
                soldMap.put(productId, qty);
            }
        }
        return soldMap;
    }

    private Map<Long, double[]> fetchReviewStatsMap(List<Product> products) {
        Map<Long, double[]> statsMap = new HashMap<>();
        if (reviewRepository == null) return statsMap;

        List<Long> ids = products.stream().map(Product::getId).toList();
        List<Object[]> rows = reviewRepository.getReviewStatsByProductIds(ids);
        if (rows != null) {
            for (Object[] row : rows) {
                Long productId = ((Number) row[0]).longValue();
                double avg = row[1] != null ? ((Number) row[1]).doubleValue() : 5.0;
                double count = row[2] != null ? ((Number) row[2]).doubleValue() : 0.0;
                statsMap.put(productId, new double[]{avg, count});
            }
        }
        return statsMap;
    }

    private ProductResponse convertToResponse(Product product, int totalSold, float finalRating, long reviewCount) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice() != null ? product.getPrice().doubleValue() : 0.0);
        response.setDiscount(product.getDiscount() != null ? product.getDiscount() : 0);
        response.setStock(product.getStock() != null ? product.getStock() : 0);
        response.setImage(product.getImage());
        response.setShopName(product.getShopName());
        response.setEta(product.getEta());

        if (product.getCategory() != null) {
            CategoryResponse catResp = new CategoryResponse();
            catResp.setId(product.getCategory().getId());
            catResp.setName(product.getCategory().getName());
            catResp.setDescription(product.getCategory().getDescription());
            catResp.setIcon(product.getCategory().getIcon());
            response.setCategory(catResp);

            response.setCategoryId(product.getCategory().getId());
            response.setCategoryName(product.getCategory().getName());
        }

        int dbSold = product.getSold() != null ? product.getSold() : 0;
        int effectiveSold = Math.max(totalSold, dbSold);
        response.setSold(effectiveSold);
        response.setSoldQuantity(effectiveSold);

        response.setRating((double) finalRating);
        response.setAverageStars((double) finalRating);
        response.setReviewCount(reviewCount);

        return response;
    }
}