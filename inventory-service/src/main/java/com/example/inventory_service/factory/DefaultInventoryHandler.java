package com.example.inventory_service.factory;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.inventory_service.model.InventoryBatch;
import com.example.inventory_service.repository.InventoryBatchRepository;

@Component
public class DefaultInventoryHandler implements InventoryHandler {

    @Autowired
    private InventoryBatchRepository repository;

    @Override
    public void updateInventory(String productId, int quantity) {
        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(productId);
        for (InventoryBatch batch : batches) {
            if (quantity <= 0) break;
            int deduct = Math.min(batch.getQuantity(), quantity);
            batch.setQuantity(batch.getQuantity() - deduct);
            quantity -= deduct;
        }
        repository.saveAll(batches);
    }
}

