package com.shop.recomendation.service.request;

import com.shop.recomendation.dto.WeatherResponse;

public interface RequestService {
    WeatherResponse getCurrentWeather() throws Exception;
}
