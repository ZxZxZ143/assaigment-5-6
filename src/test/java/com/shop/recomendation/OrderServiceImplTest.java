package com.shop.recomendation;

import com.shop.recomendation.db.model.Order;
import com.shop.recomendation.db.model.User;
import com.shop.recomendation.db.repository.OrderRepository;
import com.shop.recomendation.db.repository.UserRepository;
import com.shop.recomendation.dto.WeatherResponse;
import com.shop.recomendation.enums.WeatherType;
import com.shop.recomendation.service.order.OrderServiceImpl;
import com.shop.recomendation.service.request.RequestService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RequestService requestService;

    @InjectMocks
    private OrderServiceImpl orderService;

    @ParameterizedTest
    @CsvSource({
            "RAIN,umbrella",
            "SUNNY,sunglasses",
            "SNOW,jacket",
            "CLOUDS,hoodie"
    })
    void suggestProduct_shouldReturnCorrectProduct(WeatherType weatherType, String expectedProduct) {
        String actual = orderService.suggestProduct(weatherType);
        assertEquals(expectedProduct, actual);
    }

    @Test
    void suggestProduct_shouldReturnHoodie_whenWeatherTypeIsNull() {
        String actual = orderService.suggestProduct(null);
        assertEquals("hoodie", actual);
    }

    @Test
    void createOrder_shouldSaveOrder_whenWeatherIsRain() throws Exception {
        Long userId = 1L;
        User user = new User();

        WeatherResponse weatherResponse = mock(WeatherResponse.class, RETURNS_DEEP_STUBS);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(requestService.getCurrentWeather()).thenReturn(weatherResponse);
        when(weatherResponse.getWeather().get(0).getMain()).thenReturn("RAIN");
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.createOrder(userId);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());

        Order savedOrder = orderCaptor.getValue();
        assertSame(user, savedOrder.getUser());
        assertEquals("umbrella", savedOrder.getProduct());

        verify(userRepository).findById(userId);
        verify(requestService).getCurrentWeather();
    }

    @Test
    void createOrder_shouldThrowException_whenUserNotFound() {
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> orderService.createOrder(userId));

        verify(userRepository).findById(userId);
        verifyNoInteractions(requestService);
        verifyNoInteractions(orderRepository);
    }

    @Test
    void createOrder_shouldPropagateException_whenApiFails() throws Exception {
        Long userId = 1L;
        User user = new User();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(requestService.getCurrentWeather()).thenThrow(new RuntimeException("API failure"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.createOrder(userId));
        assertEquals("API failure", ex.getMessage());

        verify(userRepository).findById(userId);
        verify(requestService).getCurrentWeather();
        verifyNoInteractions(orderRepository);
    }

    @Test
    void createOrder_shouldPropagateException_whenDatabaseSaveFails() throws Exception {
        Long userId = 1L;
        User user = new User();

        WeatherResponse weatherResponse = mock(WeatherResponse.class, RETURNS_DEEP_STUBS);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(requestService.getCurrentWeather()).thenReturn(weatherResponse);
        when(weatherResponse.getWeather().get(0).getMain()).thenReturn("SUNNY");
        when(orderRepository.save(any(Order.class))).thenThrow(new RuntimeException("DB failure"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.createOrder(userId));
        assertEquals("DB failure", ex.getMessage());

        verify(userRepository).findById(userId);
        verify(requestService).getCurrentWeather();
        verify(orderRepository).save(any(Order.class));
    }
}