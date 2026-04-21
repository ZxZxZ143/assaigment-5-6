package com.shop.recomendation;

import com.shop.recomendation.db.model.Order;
import com.shop.recomendation.db.model.User;
import com.shop.recomendation.db.repository.OrderRepository;
import com.shop.recomendation.db.repository.UserRepository;
import com.shop.recomendation.service.order.OrderService;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderFlowIntegrationTest {

    private static MockWebServer mockWebServer;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) throws IOException {
        if (mockWebServer == null) {
            mockWebServer = new MockWebServer();
            mockWebServer.start();
        }
        registry.add("weather.props.url", () -> mockWebServer.url("/weather").toString());
    }

    @AfterAll
    static void tearDown() throws IOException {
        if (mockWebServer != null) {
            mockWebServer.shutdown();
        }
    }

    @BeforeEach
    void cleanDb() {
        orderRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createUserAndOrderFlow_shouldStoreDataAndKeepRelationship() throws Exception {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "weather": [
                            { "main": "SNOW" }
                          ]
                        }
                        """));

        User user = createTestUser();

        orderService.createOrder(user.getId());

        List<Order> orders = orderRepository.findAll();
        assertThat(orders).hasSize(1);

        Order savedOrder = orders.get(0);
        assertThat(savedOrder.getProduct()).isEqualTo("jacket");
        assertThat(savedOrder.getUser()).isNotNull();
        assertThat(savedOrder.getUser().getId()).isEqualTo(user.getId());

        RecordedRequest request = mockWebServer.takeRequest();
        assertThat(request.getMethod()).isEqualTo("GET");
        assertThat(request.getPath()).isEqualTo("/weather");
    }

    private User createTestUser() {
        User user = new User();

         user.setName("Test User");
         user.setCity("Almaty");

        return userRepository.save(user);
    }
}
