package com.shop.recomendation.controller;

import com.shop.recomendation.dto.OrderResponse;
import com.shop.recomendation.service.order.OrderService;
import com.shop.recomendation.service.request.RequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendation")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @GetMapping()
    public ResponseEntity<OrderResponse> getRecommendation(@RequestParam Long userId) throws Exception{
        return ResponseEntity.ok(orderService.createOrder(userId));
    }
}
