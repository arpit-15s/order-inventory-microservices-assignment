package com.example.inventory_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.inventory_service.dto.CreateInventoryRequest;
import com.example.inventory_service.dto.CreateInventoryRequest.BatchRequest;
import com.example.inventory_service.factory.InventoryHandlerFactory;
import com.example.inventory_service.model.InventoryBatch;
import com.example.inventory_service.repository.InventoryBatchRepository;

@Service
public class InventoryService {

    @Autowired
    private InventoryBatchRepository repository;

    @Autowired
    private InventoryHandlerFactory factory;

    public void addProductWithBatches(CreateInventoryRequest request) {
        if (request.getBatches() == null) return;
    
        for (BatchRequest batchReq : request.getBatches()) {
            InventoryBatch batch = new InventoryBatch();
            batch.setProductId(request.getProductId());
            batch.setQuantity(batchReq.getQuantity());
            batch.setExpiryDate(batchReq.getExpiryDate());
    
            repository.save(batch);
        }
    }
    
    public List<InventoryBatch> getBatches(String productId) {
        return repository.findByProductIdOrderByExpiryDateAsc(productId);
    }

    public void updateInventory(String productId, int quantity) {
        factory.getHandler("default").updateInventory(productId, quantity);
    }
}

