package com.buildrun.ecommerce.controller.dto;

import com.buildrun.ecommerce.entity.OrderItemEntity;

import java.math.BigDecimal;

public record OrderItemResponseDto(BigDecimal salesPrice,
                                   Integer quantity,
                                   ProductResponseDto product) {
    public static OrderItemResponseDto fromEntity(OrderItemEntity entity) {
        return new OrderItemResponseDto(
                entity.getSalePrice(),
                entity.getQuantity(),
                ProductResponseDto.fromEntity(entity.getId().getProduct())
        );
    }
}
