package com.shop.recomendation.service.request;

import com.shop.recomendation.dto.WeatherResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class RequestServiceImpl implements RequestService {
    @Value("${weather.props.url}")
    private String url;

    private final ObjectMapper objectMapper;

    @Override
    public WeatherResponse getCurrentWeather() throws Exception {
        String url = String.format(this.url);

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException("Ошибка API: " + response.statusCode() + " -> " + response.body());
        }
        System.out.println(response.body());
        return objectMapper.readValue(response.body(), WeatherResponse.class);
    }
}
