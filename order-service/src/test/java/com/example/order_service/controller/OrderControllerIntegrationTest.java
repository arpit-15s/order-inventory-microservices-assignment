package com.example.order_service.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import com.example.order_service.model.OrderEntity;
import com.example.order_service.model.repository.OrderRepository;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "inventory.service.url=http://localhost:8081"
})
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository repository;

    @MockBean
    private RestTemplate restTemplate;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        when(restTemplate.postForObject(anyString(), isNull(), eq(String.class)))
            .thenReturn("Inventory updated");
    }

    @Test
    void testPlaceOrder_Success() throws Exception {
        mockMvc.perform(post("/order")
                .param("productId", "PROD001")
                .param("quantity", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        List<OrderEntity> orders = repository.findAll();
        assertEquals(1, orders.size());
        assertEquals("PROD001", orders.get(0).getProductId());
        assertEquals(10, orders.get(0).getQuantity());
        assertNotNull(orders.get(0).getDate());
        assertEquals(LocalDate.now(), orders.get(0).getDate());

        verify(restTemplate).postForObject(
            contains("/inventory/update"),
            isNull(),
            eq(String.class)
        );
    }

    @Test
    void testPlaceOrder_MultipleOrders() throws Exception {
        mockMvc.perform(post("/order")
                .param("productId", "PROD001")
                .param("quantity", "10"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/order")
                .param("productId", "PROD002")
                .param("quantity", "20"))
                .andExpect(status().isOk());

        List<OrderEntity> orders = repository.findAll();
        assertEquals(2, orders.size());
        verify(restTemplate, times(2)).postForObject(anyString(), isNull(), eq(String.class));
    }
}

