package com.shop.recomendation.service.order;

import com.shop.recomendation.db.model.Order;
import com.shop.recomendation.db.model.User;
import com.shop.recomendation.db.repository.OrderRepository;
import com.shop.recomendation.db.repository.UserRepository;
import com.shop.recomendation.dto.OrderResponse;
import com.shop.recomendation.dto.WeatherResponse;
import com.shop.recomendation.enums.WeatherType;
import com.shop.recomendation.service.request.RequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RequestService  requestService;

    @Override
    public String suggestProduct(WeatherType weatherType) {
        if (weatherType == null) {
            return "hoodie";
        }

        return switch (weatherType) {
            case RAIN -> "umbrella";
            case SUNNY -> "sunglasses";
            case SNOW -> "jacket";
            case CLOUDS -> "hoodie";
        };
    }

    @Override
    public OrderResponse createOrder(Long userId) throws Exception {
        User user = userRepository.findById(userId).orElseThrow(RuntimeException::new);
        Order order = new Order();
        order.setUser(user);

        WeatherResponse currentWeather = requestService.getCurrentWeather();

        order.setProduct(this.suggestProduct(WeatherType.from(currentWeather.getWeather().get(0).getMain())));
        order = orderRepository.save(order);

        return new OrderResponse(order.getId(), userId, order.getProduct());
    }
}
