package com.example.inventory_service.dto;

import java.time.LocalDate;
import java.util.List;

public class CreateInventoryRequest {

    private String productId;
    private List<BatchRequest> batches;

    public static class BatchRequest {
        private int quantity;
        private LocalDate expiryDate;

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public LocalDate getExpiryDate() {
            return expiryDate;
        }

        public void setExpiryDate(LocalDate expiryDate) {
            this.expiryDate = expiryDate;
        }
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public List<BatchRequest> getBatches() {
        return batches;
    }

    public void setBatches(List<BatchRequest> batches) {
        this.batches = batches;
    }
}

