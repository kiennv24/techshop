package backend.controller;

import backend.dto.response.ApiResponse;
import backend.dto.response.ProductResponse;
import backend.entity.Favorite;
import backend.entity.Product;
import backend.entity.User;
import backend.exception.ResourceNotFoundException;
import backend.repository.FavoriteRepository;
import backend.repository.ProductRepository;
import backend.repository.UserRepository;
import backend.service.impl.ProductServiceImpl;
import backend.until.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/favorites")
@CrossOrigin(origins = "*")
public class FavoriteController {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductServiceImpl productService;

    @Autowired
    private SecurityUtils securityUtils;

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getUserFavorites(@PathVariable Long userId) {
        securityUtils.verifyUserAccess(userId);
        List<Favorite> favorites = favoriteRepository.findByUser_IdOrderByCreatedAtDesc(userId);
        List<Product> products = favorites.stream().map(Favorite::getProduct).toList();
        List<ProductResponse> response = productService.mapProductList(products);
        return ResponseEntity.ok(new ApiResponse<>(true, "Tải danh sách yêu thích thành công", response));
    }

    @GetMapping("/user/{userId}/ids")
    public ResponseEntity<ApiResponse<List<Long>>> getUserFavoriteIds(@PathVariable Long userId) {
        securityUtils.verifyUserAccess(userId);
        List<Long> ids = favoriteRepository.findProductIdsByUserId(userId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", ids));
    }

    @PostMapping("/toggle")
    @Transactional
    public ResponseEntity<ApiResponse<Boolean>> toggleFavorite(
            @RequestParam Long userId,
            @RequestParam Long productId) {
        securityUtils.verifyUserAccess(userId);
        Optional<Favorite> existing = favoriteRepository.findByUser_IdAndProduct_Id(userId, productId);
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return ResponseEntity.ok(new ApiResponse<>(true, "Đã bỏ khỏi danh sách yêu thích", false));
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setProduct(product);
        favoriteRepository.save(favorite);

        return ResponseEntity.ok(new ApiResponse<>(true, "Đã thêm vào danh sách yêu thích", true));
    }
}
