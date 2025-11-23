package com.example.order_service.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.order_service.model.OrderEntity;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

}

