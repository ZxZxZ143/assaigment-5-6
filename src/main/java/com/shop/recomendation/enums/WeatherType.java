package com.shop.recomendation.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum WeatherType {
    RAIN("rain"),
    CLOUDS("clouds"),
    SUNNY("sunny"),
    SNOW("snow");

    private final String value;

    WeatherType(String value) {
        this.value = value;
    }

    public static WeatherType from(String value) {
        if (value == null || value.isBlank()) {
            return CLOUDS;
        }

        return Arrays.stream(values())
                .filter(type -> type.value.equalsIgnoreCase(value))
                .findFirst()
                .orElse(CLOUDS);
    }
}
