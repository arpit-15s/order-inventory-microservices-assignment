package com.example.inventory_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.RequestBody;

import com.example.inventory_service.dto.CreateInventoryRequest;
import com.example.inventory_service.model.InventoryBatch;
import com.example.inventory_service.service.InventoryService;



@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private InventoryService service;

    //I have used this endpoint for testing, please ignore it
    @PostMapping("/add") 
    public String addProductWithBatches(@RequestBody CreateInventoryRequest request) {
        service.addProductWithBatches(request);
        return "Product and batches added successfully!";
    }
    @GetMapping("/{productId}")
    public List<InventoryBatch> getInventory(@PathVariable String productId) {
        return service.getBatches(productId);
    }

    @PostMapping("/update")
    public String update(@RequestParam String productId, @RequestParam int quantity) {
        service.updateInventory(productId, quantity);
        return "Inventory updated";
    }
}

