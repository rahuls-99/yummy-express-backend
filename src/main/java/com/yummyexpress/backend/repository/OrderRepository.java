package com.yummyexpress.backend.repository;

import com.yummyexpress.backend.entity.Order;
import com.yummyexpress.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserOrderByCreatedAtDesc(User user);
}
