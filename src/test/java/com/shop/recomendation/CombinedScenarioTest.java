package com.shop.recomendation;

import com.shop.recomendation.db.model.Order;
import com.shop.recomendation.db.model.User;
import com.shop.recomendation.db.repository.OrderRepository;
import com.shop.recomendation.db.repository.UserRepository;
import com.shop.recomendation.dto.WeatherResponse;
import com.shop.recomendation.service.order.OrderService;
import com.shop.recomendation.service.request.RequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CombinedScenarioTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @MockitoBean
    private RequestService requestService;

    @BeforeEach
    void cleanDb() {
        orderRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createOrder_shouldUseRealDbAndMockedApi() throws Exception {
        WeatherResponse weatherResponse = Mockito.mock(WeatherResponse.class, RETURNS_DEEP_STUBS);
        when(weatherResponse.getWeather().get(0).getMain()).thenReturn("SUNNY");
        when(requestService.getCurrentWeather()).thenReturn(weatherResponse);

        User user = createTestUser();

        orderService.createOrder(user.getId());

        List<Order> orders = orderRepository.findAll();
        assertThat(orders).hasSize(1);

        Order savedOrder = orders.get(0);
        assertThat(savedOrder.getProduct()).isEqualTo("sunglasses");
        assertThat(savedOrder.getUser()).isNotNull();
        assertThat(savedOrder.getUser().getId()).isEqualTo(user.getId());

        verify(requestService).getCurrentWeather();
    }

    private User createTestUser() {
        User user = new User();

        user.setName("Test User");
        user.setCity("Almaty");

        return userRepository.save(user);
    }
}