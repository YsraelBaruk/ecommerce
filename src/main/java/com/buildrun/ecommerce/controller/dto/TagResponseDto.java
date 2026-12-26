package com.buildrun.ecommerce.controller.dto;

import com.buildrun.ecommerce.entity.TagEntity;

public record TagResponseDto(Long tagId,
                             String name) {
    public static TagResponseDto fromEntity(TagEntity entity) {
        return new TagResponseDto(
                entity.getTagId(),
                entity.getName()
        );
    }
}
