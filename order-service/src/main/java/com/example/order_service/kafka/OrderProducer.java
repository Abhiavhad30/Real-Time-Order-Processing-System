package com.example.order_service.kafka;

import com.example.order_service.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${order.topic.created}")
    private String topicName;

    public void sendOrderEvent(Order order) {
        kafkaTemplate.send(topicName, order);
        System.out.println(" Published order event for: " + order.getId());
    }

}
