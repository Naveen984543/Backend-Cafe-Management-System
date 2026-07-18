package com.cafe.cafe_management_system.serviceImpl;

import com.cafe.cafe_management_system.dto.MenuItemRequest;
import com.cafe.cafe_management_system.dto.MenuItemResponse;
import com.cafe.cafe_management_system.entity.MenuItem;
import com.cafe.cafe_management_system.exception.ResourceNotFoundException;
import com.cafe.cafe_management_system.repository.MenuItemRepository;
import com.cafe.cafe_management_system.service.MenuItemService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuItemServiceImpl implements MenuItemService {

    private final MenuItemRepository menuItemRepository;

    public MenuItemServiceImpl(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    public MenuItemResponse addItem(MenuItemRequest request) {
        MenuItem item = new MenuItem();
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setCategory(request.getCategory());
        item.setQuantityAvailable(request.getQuantityAvailable());
        item.setAvailable(request.getAvailable() == null || request.getAvailable());

        return toResponse(menuItemRepository.save(item));
    }

    @Override
    public MenuItemResponse updateItem(Long id, MenuItemRequest request) {
        MenuItem item = findItemOrThrow(id);

        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setCategory(request.getCategory());
        item.setQuantityAvailable(request.getQuantityAvailable());
        if (request.getAvailable() != null) {
            item.setAvailable(request.getAvailable());
        }

        return toResponse(menuItemRepository.save(item));
    }

    @Override
    public void deleteItem(Long id) {
        MenuItem item = findItemOrThrow(id);
        menuItemRepository.delete(item);
    }

    @Override
    public MenuItemResponse updateStock(Long id, int newQuantity) {
        MenuItem item = findItemOrThrow(id);
        item.setQuantityAvailable(newQuantity);
        return toResponse(menuItemRepository.save(item));
    }

    @Override
    public List<MenuItemResponse> getAllItems() {
        return menuItemRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MenuItemResponse> getAvailableItems() {
        return menuItemRepository.findByAvailableTrueAndQuantityAvailableGreaterThan(0).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private MenuItem findItemOrThrow(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
    }

    private MenuItemResponse toResponse(MenuItem item) {
        return new MenuItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getCategory(),
                item.getQuantityAvailable(),
                item.isAvailable()
        );
    }
}