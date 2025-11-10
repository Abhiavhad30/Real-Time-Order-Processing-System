package com.example.product_service.service;

import com.example.product_service.kafka.ProductEvent;
import com.example.product_service.kafka.ProductProducer;
import com.example.product_service.model.Product;
import com.example.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repo;
    private final ProductProducer producer;

    public Product createProduct(Product prod) {
        Product saved = repo.save(prod);
        producer.publish(ProductEvent.builder()
                .eventType("CREATED")
                .productId(saved.getProductId())
                .name(saved.getName())
                .category(saved.getCategory())
                .price(saved.getPrice())
                .stock(saved.getStock())
                .build());
        return saved;
    }

    public Product updateProduct(String id, Product update) {
        Optional<Product> opt = repo.findById(id);
        if (opt.isEmpty()) throw new IllegalArgumentException("Product not found: " + id);
        Product exist = opt.get();
        exist.setName(update.getName());
        exist.setDescription(update.getDescription());
        exist.setPrice(update.getPrice());
        exist.setStock(update.getStock());
        exist.setCategory(update.getCategory());
        exist.setActive(update.isActive());
        Product saved = repo.save(exist);

        producer.publish(ProductEvent.builder()
                .eventType("UPDATED")
                .productId(saved.getProductId())
                .name(saved.getName())
                .category(saved.getCategory())
                .price(saved.getPrice())
                .stock(saved.getStock())
                .build());
        return saved;
    }

    public void deleteProduct(String id) {
        // soft delete preferred => mark active=false. But here we show both
        Optional<Product> opt = repo.findById(id);
        if (opt.isEmpty()) throw new IllegalArgumentException("Product not found: " + id);
        Product p = opt.get();
        p.setActive(false);
        repo.save(p);

        producer.publish(ProductEvent.builder()
                .eventType("DELETED")
                .productId(p.getProductId())
                .name(p.getName())
                .build());
    }

    public List<Product> listActiveProducts() {
        return repo.findByActiveTrue();
    }

    public Optional<Product> findById(String id) {
        return repo.findById(id);
    }
}
