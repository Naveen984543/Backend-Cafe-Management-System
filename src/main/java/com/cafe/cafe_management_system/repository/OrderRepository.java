package com.cafe.cafe_management_system.repository;

import com.cafe.cafe_management_system.entity.Order;
import com.cafe.cafe_management_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserOrderByOrderTimeDesc(User user);

    List<Order> findAllByOrderByOrderTimeDesc();
}