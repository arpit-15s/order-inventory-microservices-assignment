package com.example.inventory_service.factory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class InventoryHandlerFactory {

    @Autowired
    private DefaultInventoryHandler defaultHandler;

    public InventoryHandler getHandler(String type) {
        return defaultHandler;
    }
}

