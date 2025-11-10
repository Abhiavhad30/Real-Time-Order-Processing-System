package com.example.product_service.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${product.topic.updated}")
    private String productUpdatedTopic;

    public void publish(ProductEvent event) {
        kafkaTemplate.send(productUpdatedTopic, event.getProductId(), event);
        // optional logging
        System.out.println("Published product event: " + event.getEventType() + " for " + event.getProductId());
    }


}
