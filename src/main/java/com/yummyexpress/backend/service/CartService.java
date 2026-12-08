package com.yummyexpress.backend.service;

import com.yummyexpress.backend.dto.CartItemRequest;
import com.yummyexpress.backend.entity.CartItem;
import com.yummyexpress.backend.entity.FoodItem;
import com.yummyexpress.backend.entity.User;
import com.yummyexpress.backend.repository.CartItemRepository;
import com.yummyexpress.backend.repository.FoodItemRepository;
import com.yummyexpress.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final FoodItemRepository foodItemRepository;
    private final UserRepository userRepository;

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public Map<String, Object> getCart(String userEmail) {
        User user = getUserByEmail(userEmail);
        List<CartItem> items = cartItemRepository.findByUserOrderByIdAsc(user);

        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalItems = 0;
        var formattedItems = new ArrayList();

        for (CartItem item : items) {
            BigDecimal lineTotal = item.getFoodItem().getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            Map<String, Object> map = new LinkedHashMap<>();
            map.put("cartItemId", item.getId());
            map.put("foodItemId", item.getFoodItem().getId());
            map.put("name", item.getFoodItem().getName());
            map.put("category", item.getFoodItem().getCategory());
            map.put("price", item.getFoodItem().getPrice());
            map.put("quantity", item.getQuantity());
            map.put("lineTotal", lineTotal);
            formattedItems.add(map);

            totalItems += item.getQuantity();
            totalAmount = totalAmount.add(lineTotal);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("items", formattedItems);
        response.put("totalItems", totalItems);
        response.put("totalAmount", totalAmount);
        return response;
    }

    @Transactional
    public Map<String, Object> addOrUpdateItem(String userEmail, CartItemRequest request) {
        User user = getUserByEmail(userEmail);
        FoodItem foodItem = foodItemRepository.findById(request.getFoodItemId())
                .orElseThrow(() -> new IllegalArgumentException("Food item not found with id: " + request.getFoodItemId()));

        if (!Boolean.TRUE.equals(foodItem.getAvailable())) {
            throw new IllegalArgumentException("Food item is currently unavailable");
        }

        CartItem cartItem = cartItemRepository.findByUserAndFoodItemId(user, foodItem.getId())
                .map(existing -> {
                    existing.setQuantity(existing.getQuantity() + request.getQuantity());
                    return existing;
                })
                .orElseGet(() -> CartItem.builder()
                        .user(user)
                        .foodItem(foodItem)
                        .quantity(request.getQuantity())
                        .build());

        cartItemRepository.save(cartItem);
        return getCart(userEmail);
    }

    @Transactional
    public Map<String, Object> setItemQuantity(String userEmail, Long cartItemId, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        User user = getUserByEmail(userEmail);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found with id: " + cartItemId));

        if (!item.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cart item does not belong to current user");
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return getCart(userEmail);
    }

    @Transactional
    public void removeItem(String userEmail, Long cartItemId) {
        User user = getUserByEmail(userEmail);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found with id: " + cartItemId));

        if (!item.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cart item does not belong to current user");
        }

        cartItemRepository.delete(item);
    }

    @Transactional
    public void clearCart(String userEmail) {
        User user = getUserByEmail(userEmail);
        cartItemRepository.deleteByUser(user);
    }
}
