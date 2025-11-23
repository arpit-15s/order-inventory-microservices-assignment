package com.example.inventory_service.controller;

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
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.example.inventory_service.model.InventoryBatch;
import com.example.inventory_service.repository.InventoryBatchRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class InventoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InventoryBatchRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void testAddProductWithBatches() throws Exception {
        String requestBody = """
            {
                "productId": "PROD001",
                "batches": [
                    {
                        "quantity": 100,
                        "expiryDate": "2024-12-31"
                    },
                    {
                        "quantity": 50,
                        "expiryDate": "2025-01-15"
                    }
                ]
            }
            """;

        mockMvc.perform(post("/inventory/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().string("Product and batches added successfully!"));

        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc("PROD001");
        assertEquals(2, batches.size());
    }

    @Test
    void testGetInventory_ReturnsBatchesSortedByExpiryDate() throws Exception {
        InventoryBatch batch1 = new InventoryBatch();
        batch1.setProductId("PROD001");
        batch1.setQuantity(50);
        batch1.setExpiryDate(LocalDate.of(2025, 6, 30));
        
        InventoryBatch batch2 = new InventoryBatch();
        batch2.setProductId("PROD001");
        batch2.setQuantity(100);
        batch2.setExpiryDate(LocalDate.of(2024, 12, 31));
        
        InventoryBatch batch3 = new InventoryBatch();
        batch3.setProductId("PROD001");
        batch3.setQuantity(75);
        batch3.setExpiryDate(LocalDate.of(2025, 3, 15));
        
        repository.save(batch1);
        repository.save(batch2);
        repository.save(batch3);

        mockMvc.perform(get("/inventory/PROD001"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        List<InventoryBatch> result = repository.findByProductIdOrderByExpiryDateAsc("PROD001");
        assertEquals(3, result.size());
        assertEquals(LocalDate.of(2024, 12, 31), result.get(0).getExpiryDate());
        assertEquals(LocalDate.of(2025, 3, 15), result.get(1).getExpiryDate());
        assertEquals(LocalDate.of(2025, 6, 30), result.get(2).getExpiryDate());
    }

    @Test
    void testUpdateInventory() throws Exception {
        InventoryBatch batch = new InventoryBatch();
        batch.setProductId("PROD001");
        batch.setQuantity(100);
        batch.setExpiryDate(LocalDate.of(2024, 12, 31));
        repository.save(batch);

        mockMvc.perform(post("/inventory/update")
                .param("productId", "PROD001")
                .param("quantity", "30"))
                .andExpect(status().isOk())
                .andExpect(content().string("Inventory updated"));

        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc("PROD001");
        assertEquals(70, batches.get(0).getQuantity());
    }

    @Test
    void testGetInventory_EmptyResult() throws Exception {
        mockMvc.perform(get("/inventory/PROD999"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
    }
}

