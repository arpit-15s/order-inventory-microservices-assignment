package com.example.order_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.order_service.model.OrderEntity;
import com.example.order_service.model.repository.OrderRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository repo;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${inventory.service.url}")
    private String inventoryUrl;

    public OrderEntity placeOrder(String productId, int quantity) {
        String url = inventoryUrl + "/inventory/update?productId=" + productId + "&quantity=" + quantity;
        restTemplate.postForObject(url, null, String.class);

        OrderEntity o = new OrderEntity();
        o.setProductId(productId);
        o.setQuantity(quantity);

        return repo.save(o);
    }
}

