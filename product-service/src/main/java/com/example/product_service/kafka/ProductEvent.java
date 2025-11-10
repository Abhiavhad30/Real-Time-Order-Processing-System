package com.example.product_service.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductEvent {

    private String eventType; // CREATED | UPDATED | DELETED
    private String productId;
    private String name;
    private String category;
    private double price;
    private int stock;
}
