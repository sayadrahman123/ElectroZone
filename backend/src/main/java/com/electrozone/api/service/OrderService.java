package com.electrozone.api.service;

import com.electrozone.api.dto.PagedResponse;
import com.electrozone.api.dto.order.CreateOrderRequest;
import com.electrozone.api.dto.order.OrderResponse;
import com.electrozone.api.entity.*;
import com.electrozone.api.exception.BadRequestException;
import com.electrozone.api.exception.ResourceNotFoundException;
import com.electrozone.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;

    @Transactional
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        // Get cart items
        List<CartItem> cartItems = cartItemRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        // Get shipping address
        Address address = addressRepository.findByIdAndUserId(request.getAddressId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", request.getAddressId()));

        // Calculate subtotal
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (!product.isInStock() || product.getStockQuantity() < item.getQuantity()) {
                throw new BadRequestException(
                        "Product '" + product.getName() + "' is out of stock or insufficient quantity");
            }
            subtotal = subtotal.add(product.getEffectivePrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        // Apply coupon
        BigDecimal discount = BigDecimal.ZERO;
        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            Coupon coupon = couponRepository.findByCodeIgnoreCase(request.getCouponCode())
                    .orElseThrow(() -> new BadRequestException("Invalid coupon code"));

            if (!coupon.isValid()) {
                throw new BadRequestException("Coupon is expired or no longer valid");
            }
            if (coupon.getMinOrderAmount() != null && subtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
                throw new BadRequestException("Minimum order amount for this coupon is ₹" + coupon.getMinOrderAmount());
            }

            if (coupon.getDiscountType() == Coupon.DiscountType.PERCENTAGE) {
                discount = subtotal.multiply(coupon.getDiscountValue()).divide(BigDecimal.valueOf(100), 2,
                        RoundingMode.HALF_UP);
                if (coupon.getMaxDiscount() != null && discount.compareTo(coupon.getMaxDiscount()) > 0) {
                    discount = coupon.getMaxDiscount();
                }
            } else {
                discount = coupon.getDiscountValue();
            }

            coupon.setUsedCount(coupon.getUsedCount() + 1);
            couponRepository.save(coupon);
        }

        // Calculate tax (18% GST)
        BigDecimal taxableAmount = subtotal.subtract(discount);
        BigDecimal tax = taxableAmount.multiply(BigDecimal.valueOf(0.18)).setScale(2, RoundingMode.HALF_UP);

        // Shipping: free above ₹999
        BigDecimal shippingCharge = subtotal.compareTo(BigDecimal.valueOf(999)) >= 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(49);

        BigDecimal totalAmount = taxableAmount.add(tax).add(shippingCharge);

        // Create order
        Order order = Order.builder()
                .orderNumber("EZ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .status(Order.OrderStatus.PENDING)
                .subtotal(subtotal)
                .discount(discount)
                .shippingCharge(shippingCharge)
                .tax(tax)
                .totalAmount(totalAmount)
                .couponCode(request.getCouponCode())
                .paymentMethod(Order.PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase()))
                .paymentStatus(Order.PaymentStatus.PENDING)
                .notes(request.getNotes())
                .shippingName(address.getFullName())
                .shippingPhone(address.getPhone())
                .shippingAddress(address.getAddressLine1()
                        + (address.getAddressLine2() != null ? ", " + address.getAddressLine2() : ""))
                .shippingCity(address.getCity())
                .shippingState(address.getState())
                .shippingZip(address.getZipCode())
                .user(User.builder().build()) // Will set id
                .build();

        // Set user via reference
        User userRef = new User();
        userRef.setId(userId);
        order.setUser(userRef);

        // Add order items & update stock
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();

            OrderItem orderItem = OrderItem.builder()
                    .quantity(cartItem.getQuantity())
                    .unitPrice(product.getEffectivePrice())
                    .totalPrice(product.getEffectivePrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                    .productName(product.getName())
                    .productSku(product.getSku())
                    .productImage(product.getImages().isEmpty() ? null : product.getImages().get(0).getImageUrl())
                    .product(product)
                    .build();

            order.addItem(orderItem);

            // Reduce stock
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            product.setTotalSold(product.getTotalSold() + cartItem.getQuantity());
            productRepository.save(product);
        }

        order = orderRepository.save(order);

        // Clear cart
        cartItemRepository.deleteByUserId(userId);

        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getUserOrders(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);

        List<OrderResponse> content = orders.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PagedResponse.<OrderResponse>builder()
                .content(content)
                .page(orders.getNumber())
                .size(orders.getSize())
                .totalElements(orders.getTotalElements())
                .totalPages(orders.getTotalPages())
                .last(orders.isLast())
                .first(orders.isFirst())
                .build();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByNumber(String orderNumber, Long userId) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "orderNumber", orderNumber));

        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Order does not belong to this user");
        }

        return mapToResponse(order);
    }

    @Transactional
    public OrderResponse cancelOrder(String orderNumber, Long userId) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "orderNumber", orderNumber));

        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Order does not belong to this user");
        }

        if (order.getStatus() != Order.OrderStatus.PENDING && order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new BadRequestException("Only pending or confirmed orders can be cancelled");
        }

        order.setStatus(Order.OrderStatus.CANCELLED);

        // Restore stock
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            product.setTotalSold(product.getTotalSold() - item.getQuantity());
            productRepository.save(product);
        }

        order = orderRepository.save(order);
        return mapToResponse(order);
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderResponse.OrderItemDto> items = order.getItems().stream()
                .map(item -> OrderResponse.OrderItemDto.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProductName())
                        .productImage(item.getProductImage())
                        .productSku(item.getProductSku())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(item.getTotalPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus().name())
                .subtotal(order.getSubtotal())
                .discount(order.getDiscount())
                .shippingCharge(order.getShippingCharge())
                .tax(order.getTax())
                .totalAmount(order.getTotalAmount())
                .couponCode(order.getCouponCode())
                .paymentMethod(order.getPaymentMethod().name())
                .paymentStatus(order.getPaymentStatus().name())
                .paymentId(order.getPaymentId())
                .trackingNumber(order.getTrackingNumber())
                .shippingCarrier(order.getShippingCarrier())
                .shippingName(order.getShippingName())
                .shippingPhone(order.getShippingPhone())
                .shippingAddress(order.getShippingAddress())
                .shippingCity(order.getShippingCity())
                .shippingState(order.getShippingState())
                .shippingZip(order.getShippingZip())
                .items(items)
                .createdAt(order.getCreatedAt())
                .build();
    }
}
