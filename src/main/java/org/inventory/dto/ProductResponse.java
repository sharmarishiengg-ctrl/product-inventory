package org.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.inventory.entity.Product;

public class ProductResponse {
    public Long id;
    public String name;
    public String description;
    public String sku;
    public BigDecimal price;
    public Integer quantity;
    public String category;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
    public Boolean priceValidated;
    
    public ProductResponse() {}
    
    public static ProductResponse from(Product product) {
        return from(product, false);
    }
    
    public static ProductResponse from(Product product, Boolean priceValidated) {
        ProductResponse response = new ProductResponse();
        response.id = product.id;
        response.name = product.name;
        response.description = product.description;
        response.sku = product.sku;
        response.price = product.price;
        response.quantity = product.quantity;
        response.category = product.category;
        response.createdAt = product.createdAt;
        response.updatedAt = product.updatedAt;
        response.priceValidated = priceValidated;
        return response;
    }
}
