package backend.service.impl;
import backend.dto.request.CartRequest;
import backend.dto.response.CartItemResponse;
import backend.entity.Cart;
import backend.entity.Product;
import backend.entity.User;
import backend.exception.ResourceNotFoundException;
import backend.repository.CartRepository;
import backend.repository.ProductRepository;
import backend.repository.UserRepository;
import backend.services.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Override
    public void addToCart(@NonNull Long userId, CartRequest request) {
        if (request.getQuantity() == null || request.getQuantity() < 1) {
            throw new RuntimeException("Số lượng sản phẩm phải lớn hơn 0");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        int availableStock = product.getStock() != null ? product.getStock() : 0;
        if (availableStock <= 0) {
            throw new RuntimeException("Sản phẩm đã hết hàng");
        }

        Cart existingCart = cartRepository.findByUser_IdAndProduct_Id(userId, request.getProductId())
                .orElse(null);

        if (existingCart != null) {
            int newQty = Math.min(existingCart.getQuantity() + request.getQuantity(), availableStock);
            existingCart.setQuantity(newQty);
            existingCart.setUpdatedAt(LocalDateTime.now());
        } else {
            Cart cart = new Cart();
            cart.setUser(user);
            cart.setProduct(product);
            cart.setQuantity(Math.min(request.getQuantity(), availableStock));
            cart.setCreatedAt(LocalDateTime.now());
            cart.setUpdatedAt(LocalDateTime.now());
            existingCart = cart;
        }
        cartRepository.save(existingCart);
    }

    @Override
    public List<CartItemResponse> getCart(Long userId) {
        List<Cart> carts = cartRepository.findByUser_Id(userId);
        return carts.stream().map(cart -> {
            Product product = cart.getProduct();
            return new CartItemResponse(
                    cart.getId(),
                    product.getId(),
                    product.getName(),
                    product.getImage(),
                    product.getPrice(),
                    cart.getQuantity(),
                    product.getDiscount() != null ? product.getDiscount() : 0,
                    product.getStock() != null ? product.getStock() : 0,
                    product.getShopName()
            );
        }).collect(Collectors.toList());
    }

    @Override
    public void updateCartItem(Long userId, Long productId, Integer quantity) {
        if (quantity == null || quantity < 1) {
            removeFromCart(userId, productId);
            return;
        }
        Cart cart = cartRepository.findByUser_IdAndProduct_Id(userId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        int availableStock = cart.getProduct().getStock() != null ? cart.getProduct().getStock() : 100;
        if (quantity > availableStock) {
            throw new RuntimeException("Số lượng vượt quá tồn kho (" + availableStock + ")");
        }
        cart.setQuantity(quantity);
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
    }
    
    @Override
    public void removeFromCart(Long userId, Long productId) {
        Cart cart = cartRepository.findByUser_IdAndProduct_Id(userId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        cartRepository.delete(cart);
    }
    
    @Override
    public void clearCart(Long userId) {
        cartRepository.deleteByUser_Id(userId);
    }
}
