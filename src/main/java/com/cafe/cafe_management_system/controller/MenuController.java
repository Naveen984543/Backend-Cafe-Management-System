package com.cafe.cafe_management_system.controller;

import com.cafe.cafe_management_system.dto.MenuItemRequest;
import com.cafe.cafe_management_system.dto.MenuItemResponse;
import com.cafe.cafe_management_system.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class MenuController {

    private final MenuItemService menuItemService;

    public MenuController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    // ===== Public / Customer-facing =====

    // Anyone (including logged-out customers scanning the QR code) can browse the menu
    @GetMapping("/api/menu")
    public ResponseEntity<List<MenuItemResponse>> getAvailableMenu() {
        return ResponseEntity.ok(menuItemService.getAvailableItems());
    }

    // ===== Admin-only management =====
    // These paths are locked to ROLE_ADMIN in SecurityConfig ("/api/admin/**")

    @PostMapping("/api/admin/menu")
    public ResponseEntity<MenuItemResponse> addItem(@Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.ok(menuItemService.addItem(request));
    }

    @GetMapping("/api/admin/menu")
    public ResponseEntity<List<MenuItemResponse>> getAllItems() {
        return ResponseEntity.ok(menuItemService.getAllItems());
    }

    @PutMapping("/api/admin/menu/{id}")
    public ResponseEntity<MenuItemResponse> updateItem(@PathVariable Long id,
                                                        @Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.ok(menuItemService.updateItem(id, request));
    }

    @DeleteMapping("/api/admin/menu/{id}")
    public ResponseEntity<Map<String, String>> deleteItem(@PathVariable Long id) {
        menuItemService.deleteItem(id);
        return ResponseEntity.ok(Map.of("message", "Menu item deleted successfully"));
    }

    // Quick endpoint for the admin to just update stock count, e.g. after a delivery
    @PatchMapping("/api/admin/menu/{id}/stock")
    public ResponseEntity<MenuItemResponse> updateStock(@PathVariable Long id,
                                                         @RequestBody Map<String, Integer> body) {
        Integer newQuantity = body.get("quantityAvailable");
        return ResponseEntity.ok(menuItemService.updateStock(id, newQuantity));
    }
}