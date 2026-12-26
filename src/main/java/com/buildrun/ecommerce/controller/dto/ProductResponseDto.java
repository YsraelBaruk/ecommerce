package com.buildrun.ecommerce.controller.dto;

import com.buildrun.ecommerce.entity.ProductEntity;
import com.buildrun.ecommerce.entity.TagEntity;

import java.util.List;

public record ProductResponseDto(Long productId,
                                 String name,
                                 List<TagResponseDto> tags) {
    public static ProductResponseDto fromEntity(ProductEntity product) {
        return new ProductResponseDto(
                product.getProductId(),
                product.getName(),
                getTags(product.getTags())
        );
    }

    private static List<TagResponseDto> getTags(List<TagEntity> tags) {
        return tags.stream()
                .map(TagResponseDto::fromEntity)
                .toList();
    }
}
