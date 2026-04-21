package com.shop.recomendation;

import com.shop.recomendation.dto.WeatherResponse;
import com.shop.recomendation.service.request.RequestServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequestServiceImplTest {

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private HttpClient httpClient;

    @Mock
    private HttpResponse<String> httpResponse;

    private RequestServiceImpl requestService;

    @BeforeEach
    void setUp() {
        requestService = new RequestServiceImpl(objectMapper);
        ReflectionTestUtils.setField(requestService, "url", "http://weather.test/current");
    }

    @Test
    void getCurrentWeather_shouldReturnWeatherResponse_whenApiReturns200() throws Exception {
        String json = "{\"weather\":[{\"main\":\"SUNNY\"}]}";
        WeatherResponse expected = mock(WeatherResponse.class);

        try (MockedStatic<HttpClient> mockedStatic = mockStatic(HttpClient.class)) {
            mockedStatic.when(HttpClient::newHttpClient).thenReturn(httpClient);

            when(httpClient.send(any(HttpRequest.class), anyBodyHandler())).thenReturn(httpResponse);
            when(httpResponse.statusCode()).thenReturn(200);
            when(httpResponse.body()).thenReturn(json);
            when(objectMapper.readValue(json, WeatherResponse.class)).thenReturn(expected);

            WeatherResponse actual = requestService.getCurrentWeather();

            assertSame(expected, actual);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), anyBodyHandler());

            HttpRequest sentRequest = requestCaptor.getValue();
            assertEquals(URI.create("http://weather.test/current"), sentRequest.uri());
            assertEquals("GET", sentRequest.method());
            assertEquals("application/json",
                    sentRequest.headers().firstValue("Accept").orElseThrow());
        }
    }

    @Test
    void getCurrentWeather_shouldThrowRuntimeException_whenStatusIsNot200() throws Exception {
        try (MockedStatic<HttpClient> mockedStatic = mockStatic(HttpClient.class)) {
            mockedStatic.when(HttpClient::newHttpClient).thenReturn(httpClient);

            when(httpClient.send(any(HttpRequest.class), anyBodyHandler())).thenReturn(httpResponse);
            when(httpResponse.statusCode()).thenReturn(500);
            when(httpResponse.body()).thenReturn("Internal Server Error");

            RuntimeException ex = assertThrows(RuntimeException.class, () -> requestService.getCurrentWeather());

            assertTrue(ex.getMessage().contains("Ошибка API: 500"));
            verify(objectMapper, never()).readValue(anyString(), eq(WeatherResponse.class));
        }
    }

    @Test
    void getCurrentWeather_shouldThrowTimeoutException_whenApiTimeoutOccurs() throws Exception {
        try (MockedStatic<HttpClient> mockedStatic = mockStatic(HttpClient.class)) {
            mockedStatic.when(HttpClient::newHttpClient).thenReturn(httpClient);

            when(httpClient.send(any(HttpRequest.class), anyBodyHandler()))
                    .thenThrow(new HttpTimeoutException("Request timed out"));

            assertThrows(HttpTimeoutException.class, () -> requestService.getCurrentWeather());
        }
    }

    @Test
    void getCurrentWeather_shouldThrowException_whenApiReturnsInvalidJson() throws Exception {
        String invalidJson = "{bad-json}";
        try (MockedStatic<HttpClient> mockedStatic = mockStatic(HttpClient.class)) {
            mockedStatic.when(HttpClient::newHttpClient).thenReturn(httpClient);

            when(httpClient.send(any(HttpRequest.class), anyBodyHandler())).thenReturn(httpResponse);
            when(httpResponse.statusCode()).thenReturn(200);
            when(httpResponse.body()).thenReturn(invalidJson);
            when(objectMapper.readValue(invalidJson, WeatherResponse.class))
                    .thenThrow(new RuntimeException("Invalid JSON"));

            RuntimeException ex = assertThrows(RuntimeException.class, () -> requestService.getCurrentWeather());
            assertEquals("Invalid JSON", ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private HttpResponse.BodyHandler<String> anyBodyHandler() {
        return (HttpResponse.BodyHandler<String>) any(HttpResponse.BodyHandler.class);
    }
}