package com.electrozone.api.service;

import com.electrozone.api.dto.product.ProductResponse;
import com.electrozone.api.entity.CartItem;
import com.electrozone.api.entity.Product;
import com.electrozone.api.entity.User;
import com.electrozone.api.exception.BadRequestException;
import com.electrozone.api.exception.ResourceNotFoundException;
import com.electrozone.api.repository.CartItemRepository;
import com.electrozone.api.repository.ProductRepository;
import com.electrozone.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductService productService;

    @Transactional(readOnly = true)
    public Map<String, Object> getCart(Long userId) {
        List<CartItem> items = cartItemRepository.findByUserIdOrderByCreatedAtDesc(userId);

        List<Map<String, Object>> cartItems = items.stream().map(item -> {
            Map<String, Object> cartItem = new HashMap<>();
            cartItem.put("id", item.getId());
            cartItem.put("quantity", item.getQuantity());
            cartItem.put("product", productService.mapToResponse(item.getProduct()));
            cartItem.put("subtotal", item.getProduct().getEffectivePrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity())));
            return cartItem;
        }).collect(Collectors.toList());

        BigDecimal totalAmount = cartItems.stream()
                .map(item -> (BigDecimal) item.get("subtotal"))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> cart = new HashMap<>();
        cart.put("items", cartItems);
        cart.put("itemCount", items.size());
        cart.put("totalAmount", totalAmount);
        return cart;
    }

    @Transactional
    public Map<String, Object> addToCart(Long userId, Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        if (!product.isInStock()) {
            throw new BadRequestException("Product is out of stock");
        }
        if (quantity > product.getStockQuantity()) {
            throw new BadRequestException("Only " + product.getStockQuantity() + " items available");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        CartItem cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId)
                .orElse(null);

        if (cartItem != null) {
            int newQty = cartItem.getQuantity() + quantity;
            if (newQty > product.getStockQuantity()) {
                throw new BadRequestException("Cannot add more. Only " + product.getStockQuantity() + " available");
            }
            cartItem.setQuantity(newQty);
        } else {
            cartItem = CartItem.builder()
                    .user(user)
                    .product(product)
                    .quantity(quantity)
                    .build();
        }

        cartItemRepository.save(cartItem);
        return getCart(userId);
    }

    @Transactional
    public Map<String, Object> updateCartItem(Long userId, Long cartItemId, int quantity) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", cartItemId));

        if (!cartItem.getUser().getId().equals(userId)) {
            throw new BadRequestException("Cart item does not belong to user");
        }

        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
        } else {
            if (quantity > cartItem.getProduct().getStockQuantity()) {
                throw new BadRequestException("Only " + cartItem.getProduct().getStockQuantity() + " available");
            }
            cartItem.setQuantity(quantity);
            cartItemRepository.save(cartItem);
        }

        return getCart(userId);
    }

    @Transactional
    public Map<String, Object> removeFromCart(Long userId, Long cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", cartItemId));

        if (!cartItem.getUser().getId().equals(userId)) {
            throw new BadRequestException("Cart item does not belong to user");
        }

        cartItemRepository.delete(cartItem);
        return getCart(userId);
    }

    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}
