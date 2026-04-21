package com.shop.recomendation.db.repository;

import com.shop.recomendation.db.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
