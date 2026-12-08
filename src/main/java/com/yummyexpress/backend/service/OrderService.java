package com.yummyexpress.backend.service;

import com.yummyexpress.backend.entity.*;
import com.yummyexpress.backend.repository.CartItemRepository;
import com.yummyexpress.backend.repository.OrderRepository;
import com.yummyexpress.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional
    public Order placeOrder(String userEmail, String deliveryAddress) {
        User user = getUserByEmail(userEmail);
        List<CartItem> cartItems = cartItemRepository.findByUserOrderByIdAsc(user);

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cannot place order with an empty cart");
        }

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PLACED)
                .deliveryAddress(
                        (deliveryAddress != null && !deliveryAddress.isBlank())
                                ? deliveryAddress.trim()
                                : "Default Delivery Address"
                )
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            FoodItem food = cartItem.getFoodItem();
            BigDecimal lineTotal = food.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            total = total.add(lineTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .foodItemId(food.getId())
                    .foodName(food.getName())
                    .price(food.getPrice())
                    .quantity(cartItem.getQuantity())
                    .build();

            order.getItems().add(orderItem);
        }

        order.setTotalAmount(total);
        Order savedOrder = orderRepository.save(order);
        cartItemRepository.deleteByUser(user);

        return savedOrder;
    }

    public List<Order> getMyOrders(String userEmail) {
        User user = getUserByEmail(userEmail);
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Order getOrderById(String userEmail, Long orderId) {
        User user = getUserByEmail(userEmail);
        return orderRepository.findByIdAndUser(orderId, user)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + orderId));
    }

    @Transactional
    public Order updateOrderStatus(String userEmail, Long orderId, OrderStatus status) {
        Order order = getOrderById(userEmail, orderId);
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
