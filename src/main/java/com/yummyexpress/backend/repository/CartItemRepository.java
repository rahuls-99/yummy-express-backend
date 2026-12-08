package com.yummyexpress.backend.repository;

import com.yummyexpress.backend.entity.CartItem;
import com.yummyexpress.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUserOrderByIdAsc(User user);

    Optional<CartItem> findByUserAndFoodItemId(User user, Long foodItemId);

    void deleteByUser(User user);
}
