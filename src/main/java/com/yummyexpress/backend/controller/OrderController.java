package com.yummyexpress.backend.controller;

import com.yummyexpress.backend.entity.Order;
import com.yummyexpress.backend.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    private String requireEmail(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        return auth.getName();
    }

    @PostMapping
    public ResponseEntity<Order> placeOrder(
            Authentication auth,
            @RequestBody(required = false) Map<String, String> body
    ) {
        String address = (body != null) ? body.get("deliveryAddress") : null;
        Order created = orderService.placeOrder(requireEmail(auth), address);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getMyOrders(Authentication auth) {
        return ResponseEntity.ok(orderService.getMyOrders(requireEmail(auth)));
    }
}
