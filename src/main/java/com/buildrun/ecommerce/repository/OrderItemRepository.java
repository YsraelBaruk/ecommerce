package com.buildrun.ecommerce.repository;

import com.buildrun.ecommerce.entity.OrderItemEntity;
import com.buildrun.ecommerce.entity.OrderItemId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItemEntity, OrderItemId> {
}
