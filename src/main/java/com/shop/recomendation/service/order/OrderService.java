package com.shop.recomendation.service.order;

import com.shop.recomendation.dto.OrderResponse;
import com.shop.recomendation.enums.WeatherType;

public interface OrderService {
    String suggestProduct(WeatherType weatherType);

    OrderResponse createOrder(Long userId) throws Exception;
}
