package com.yummyexpress.backend.controller;

import com.yummyexpress.backend.dto.CartItemRequest;
import com.yummyexpress.backend.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;

    private String requireEmail(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        return auth.getName();
    }

    @GetMapping
    public ResponseEntity> getCart(Authentication auth) {
        return ResponseEntity.ok(cartService.getCart(requireEmail(auth)));
    }

    @PostMapping
    public ResponseEntity> addItem(
            Authentication auth,
            @Valid @RequestBody CartItemRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.addOrUpdateItem(requireEmail(auth), request));
    }

    @DeleteMapping("/{cartItemId}")
    public ResponseEntity> removeItem(
            Authentication auth,
            @PathVariable Long cartItemId
    ) {
        cartService.removeItem(requireEmail(auth), cartItemId);
        return ResponseEntity.ok(Map.of("message", "Item removed from cart"));
    }

    @DeleteMapping
    public ResponseEntity> clearCart(Authentication auth) {
        cartService.clearCart(requireEmail(auth));
        return ResponseEntity.ok(Map.of("message", "Cart cleared"));
    }
}
