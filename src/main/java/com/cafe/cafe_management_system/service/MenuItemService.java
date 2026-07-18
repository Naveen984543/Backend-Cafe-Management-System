package com.cafe.cafe_management_system.service;

import com.cafe.cafe_management_system.dto.MenuItemRequest;
import com.cafe.cafe_management_system.dto.MenuItemResponse;

import java.util.List;

public interface MenuItemService {

    MenuItemResponse addItem(MenuItemRequest request);

    MenuItemResponse updateItem(Long id, MenuItemRequest request);

    void deleteItem(Long id);

    MenuItemResponse updateStock(Long id, int newQuantity);

    List<MenuItemResponse> getAllItems(); // admin view - includes hidden/out-of-stock

    List<MenuItemResponse> getAvailableItems(); // public/customer view
}