package com.yummyexpress.backend.controller;

import com.yummyexpress.backend.dto.FoodItemRequest;
import com.yummyexpress.backend.entity.FoodItem;
import com.yummyexpress.backend.service.FoodItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FoodItemController {

    private final FoodItemService foodItemService;

    @GetMapping
    public ResponseEntity<List<FoodItem>> getAllItems(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean available
    ) {
        return ResponseEntity.ok(foodItemService.getAllItems(category, available));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getItemById(@PathVariable Long id) {
        return ResponseEntity.ok(foodItemService.getItemById(id));
    }

    @PostMapping
    public ResponseEntity<?> createItem(@Valid @RequestBody FoodItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(foodItemService.createItem(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateItem(@PathVariable Long id, @Valid @RequestBody FoodItemRequest request) {
        return ResponseEntity.ok(foodItemService.updateItem(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable Long id) {
        foodItemService.deleteItem(id);
        return ResponseEntity.ok(Map.of("message", "Food item deleted successfully"));
    }
}
