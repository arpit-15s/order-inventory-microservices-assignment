package com.example.order_service.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class OrderEntity {
    @Id
    @GeneratedValue
    private Long id;

    private String productId;
    private int quantity;
    private LocalDate date = LocalDate.now();
}

