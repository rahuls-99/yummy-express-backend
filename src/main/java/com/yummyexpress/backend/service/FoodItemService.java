package com.yummyexpress.backend.service;

import com.yummyexpress.backend.dto.FoodItemRequest;
import com.yummyexpress.backend.entity.FoodItem;
import com.yummyexpress.backend.repository.FoodItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FoodItemService {

    private final FoodItemRepository foodItemRepository;

    public List<FoodItem> getAllItems(String category, Boolean onlyAvailable) {
        if (category != null && !category.isBlank()) {
            return foodItemRepository.findByCategoryIgnoreCase(category.trim());
        }
        if (Boolean.TRUE.equals(onlyAvailable)) {
            return foodItemRepository.findByAvailableTrue();
        }
        return foodItemRepository.findAll();
    }

    public FoodItem getItemById(Long id) {
        return foodItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Food item not found with id: " + id));
    }

    public FoodItem createItem(FoodItemRequest request) {
        FoodItem item = FoodItem.builder()
                .name(request.getName().trim())
                .description(request.getDescription() != null ? request.getDescription().trim() : null)
                .category(request.getCategory().trim())
                .price(request.getPrice())
                .available(request.getAvailable() != null ? request.getAvailable() : true)
                .imageUrl(request.getImageUrl() != null ? request.getImageUrl().trim() : null)
                .build();

        return foodItemRepository.save(item);
    }

    public FoodItem updateItem(Long id, FoodItemRequest request) {
        FoodItem item = getItemById(id);
        item.setName(request.getName().trim());
        item.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        item.setCategory(request.getCategory().trim());
        item.setPrice(request.getPrice());
        if (request.getAvailable() != null) {
            item.setAvailable(request.getAvailable());
        }
        item.setImageUrl(request.getImageUrl() != null ? request.getImageUrl().trim() : null);

        return foodItemRepository.save(item);
    }

    public void deleteItem(Long id) {
        FoodItem item = getItemById(id);
        foodItemRepository.delete(item);
    }
}
