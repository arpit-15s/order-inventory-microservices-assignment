package com.example.inventory_service.factory;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.inventory_service.model.InventoryBatch;
import com.example.inventory_service.repository.InventoryBatchRepository;

@ExtendWith(MockitoExtension.class)
class DefaultInventoryHandlerTest {

    @Mock
    private InventoryBatchRepository repository;

    @InjectMocks
    private DefaultInventoryHandler handler;

    private List<InventoryBatch> batches;

    @BeforeEach
    void setUp() {
        batches = new ArrayList<>();
        
        InventoryBatch batch1 = new InventoryBatch();
        batch1.setId(1L);
        batch1.setProductId("PROD001");
        batch1.setQuantity(100);
        batch1.setExpiryDate(LocalDate.of(2024, 12, 31));
        
        InventoryBatch batch2 = new InventoryBatch();
        batch2.setId(2L);
        batch2.setProductId("PROD001");
        batch2.setQuantity(50);
        batch2.setExpiryDate(LocalDate.of(2025, 1, 15));
        
        batches.add(batch1);
        batches.add(batch2);
    }

    @Test
    void testUpdateInventory_DeductsFromFirstBatch() {
        when(repository.findByProductIdOrderByExpiryDateAsc("PROD001")).thenReturn(batches);

        handler.updateInventory("PROD001", 50);

        ArgumentCaptor<List<InventoryBatch>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        
        List<InventoryBatch> savedBatches = captor.getValue();
        assertEquals(50, savedBatches.get(0).getQuantity());
        assertEquals(50, savedBatches.get(1).getQuantity());
    }

    @Test
    void testUpdateInventory_DeductsFromMultipleBatches() {
        when(repository.findByProductIdOrderByExpiryDateAsc("PROD001")).thenReturn(batches);

        handler.updateInventory("PROD001", 120);

        ArgumentCaptor<List<InventoryBatch>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        
        List<InventoryBatch> savedBatches = captor.getValue();
        assertEquals(0, savedBatches.get(0).getQuantity());
        assertEquals(30, savedBatches.get(1).getQuantity());
    }

    @Test
    void testUpdateInventory_RespectsExpiryDateOrder() {
        when(repository.findByProductIdOrderByExpiryDateAsc("PROD001")).thenReturn(batches);

        handler.updateInventory("PROD001", 30);

        ArgumentCaptor<List<InventoryBatch>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        
        List<InventoryBatch> savedBatches = captor.getValue();
        assertEquals(70, savedBatches.get(0).getQuantity());
        assertEquals(50, savedBatches.get(1).getQuantity());
    }
}

