package com.example.order_service.controller;

import com.example.order_service.kafka.OrderProducer;
import com.example.order_service.model.Order;
import com.example.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderProducer orderProducer;

    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody Order order){
        order.setStatus("created");
        Order savedOrder = orderRepository.save(order);
        orderProducer.sendOrderEvent(savedOrder);
        return ResponseEntity.ok(savedOrder);
    }

    @GetMapping
    public List<Order> getAllOrders(){
        return orderRepository.findAll();
    }

    @DeleteMapping("/{id}")
    public void deleteOrderById(@PathVariable String id){
         orderRepository.deleteById(id);

    }

}
