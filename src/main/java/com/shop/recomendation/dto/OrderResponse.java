package com.shop.recomendation.dto;

public record OrderResponse(
        Long id,
        Long userId,
        String product
) {

}
