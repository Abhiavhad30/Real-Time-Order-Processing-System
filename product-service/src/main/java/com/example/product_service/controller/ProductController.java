package com.example.product_service.controller;

import com.example.product_service.model.Product;
import com.example.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    @PreAuthorize("hasAnyAuthority('Role_USER', 'Role_ADMIN')")
    @GetMapping
    public ResponseEntity<List<Product>> list() {
        return ResponseEntity.ok(service.listActiveProducts());
    }

    @PreAuthorize("hasAnyAuthority('Role_USER', 'Role_ADMIN')")
    @GetMapping("/{productId}")
    public ResponseEntity<Product> get(@PathVariable String productId) {
        return service.findById(productId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Admin: create product
    @PreAuthorize("hasAuthority('Role_ADMIN')")
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Product p) {
        Product saved = service.createProduct(p);
        return ResponseEntity.created(URI.create("/products/" + saved.getProductId())).body(saved);
    }

    // Admin: update
    @PreAuthorize("hasAuthority('Role_ADMIN')")
    @PutMapping("/{productId}")
    public ResponseEntity<?> update(@PathVariable String productId, @Valid @RequestBody Product p) {
        try {
            Product saved = service.updateProduct(productId, p);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Admin: delete (soft)
    @PreAuthorize("hasAuthority('Role_ADMIN')")
    @DeleteMapping("/{productId}")
    public ResponseEntity<?> delete(@PathVariable String productId) {
        try {
            service.deleteProduct(productId);
            return ResponseEntity.ok().body("Deleted");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }



}
