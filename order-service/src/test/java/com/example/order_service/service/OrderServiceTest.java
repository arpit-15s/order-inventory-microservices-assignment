package com.example.order_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import com.example.order_service.model.OrderEntity;
import com.example.order_service.model.repository.OrderRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository repository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private OrderService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "inventoryUrl", "http://localhost:8081");
    }

    @Test
    void testPlaceOrder_Success() {
        when(restTemplate.postForObject(anyString(), isNull(), eq(String.class)))
            .thenReturn("Inventory updated");
        
        OrderEntity savedOrder = new OrderEntity();
        savedOrder.setId(1L);
        savedOrder.setProductId("PROD001");
        savedOrder.setQuantity(10);
        
        when(repository.save(any(OrderEntity.class))).thenReturn(savedOrder);

        OrderEntity result = service.placeOrder("PROD001", 10);

        assertNotNull(result);
        assertEquals("PROD001", result.getProductId());
        assertEquals(10, result.getQuantity());
        
        verify(restTemplate).postForObject(
            contains("/inventory/update"),
            isNull(),
            eq(String.class)
        );
        
        ArgumentCaptor<OrderEntity> orderCaptor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(repository).save(orderCaptor.capture());
        assertEquals("PROD001", orderCaptor.getValue().getProductId());
        assertEquals(10, orderCaptor.getValue().getQuantity());
    }

    @Test
    void testPlaceOrder_CallsInventoryServiceWithCorrectUrl() {
        when(restTemplate.postForObject(anyString(), isNull(), eq(String.class)))
            .thenReturn("Inventory updated");
        when(repository.save(any(OrderEntity.class))).thenAnswer(invocation -> {
            OrderEntity order = invocation.getArgument(0);
            order.setId(1L);
            return order;
        });

        service.placeOrder("PROD001", 25);

        verify(restTemplate).postForObject(
            eq("http://localhost:8081/inventory/update?productId=PROD001&quantity=25"),
            isNull(),
            eq(String.class)
        );
    }
}

