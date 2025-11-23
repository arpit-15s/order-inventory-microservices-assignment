package com.example.inventory_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.inventory_service.dto.CreateInventoryRequest;
import com.example.inventory_service.dto.CreateInventoryRequest.BatchRequest;
import com.example.inventory_service.factory.InventoryHandlerFactory;
import com.example.inventory_service.model.InventoryBatch;
import com.example.inventory_service.repository.InventoryBatchRepository;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryBatchRepository repository;

    @Mock
    private InventoryHandlerFactory factory;

    @InjectMocks
    private InventoryService service;

    private CreateInventoryRequest request;

    @BeforeEach
    void setUp() {
        List<BatchRequest> batches = new ArrayList<>();
        BatchRequest batch1 = new BatchRequest();
        batch1.setQuantity(100);
        batch1.setExpiryDate(LocalDate.of(2024, 12, 31));
        
        BatchRequest batch2 = new BatchRequest();
        batch2.setQuantity(50);
        batch2.setExpiryDate(LocalDate.of(2025, 1, 15));
        
        batches.add(batch1);
        batches.add(batch2);

        request = new CreateInventoryRequest();
        request.setProductId("PROD001");
        request.setBatches(batches);
    }

    @Test
    void testAddProductWithBatches_Success() {
        service.addProductWithBatches(request);
        verify(repository, times(2)).save(any(InventoryBatch.class));
    }

    @Test
    void testAddProductWithBatches_WithNullBatches() {
        request.setBatches(null);
        service.addProductWithBatches(request);
        verify(repository, never()).save(any(InventoryBatch.class));
    }

    @Test
    void testAddProductWithBatches_WithEmptyBatches() {
        request.setBatches(new ArrayList<>());
        service.addProductWithBatches(request);
        verify(repository, never()).save(any(InventoryBatch.class));
    }

    @Test
    void testGetBatches_Success() {
        List<InventoryBatch> expectedBatches = new ArrayList<>();
        InventoryBatch batch = new InventoryBatch();
        batch.setProductId("PROD001");
        batch.setQuantity(100);
        expectedBatches.add(batch);

        when(repository.findByProductIdOrderByExpiryDateAsc("PROD001"))
            .thenReturn(expectedBatches);

        List<InventoryBatch> result = service.getBatches("PROD001");
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository).findByProductIdOrderByExpiryDateAsc("PROD001");
    }

    @Test
    void testUpdateInventory_DelegatesToFactory() {
        var mockHandler = mock(com.example.inventory_service.factory.InventoryHandler.class);
        when(factory.getHandler("default")).thenReturn(mockHandler);

        service.updateInventory("PROD001", 10);
        
        verify(factory).getHandler("default");
        verify(mockHandler).updateInventory("PROD001", 10);
    }
}

