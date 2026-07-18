package com.cafe.cafe_management_system.repository;

import com.cafe.cafe_management_system.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    // Used for the public/customer-facing menu - only items admin marked
    // available AND that still have stock
    List<MenuItem> findByAvailableTrueAndQuantityAvailableGreaterThan(int quantity);
}