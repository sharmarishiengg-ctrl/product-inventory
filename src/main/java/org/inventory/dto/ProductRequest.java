package org.inventory.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class ProductRequest {
    @NotBlank
    public String name;
    
    public String description;
    
    @NotBlank
    public String sku;
    
    @NotNull
    @Positive
    public BigDecimal price;
    
    @NotNull
    public Integer quantity;
    
    @NotBlank
    public String category;
    
    public ProductRequest() {}
    
    public ProductRequest(String name, String description, String sku,
                         BigDecimal price, Integer quantity, String category) {
        this.name = name;
        this.description = description;
        this.sku = sku;
        this.price = price;
        this.quantity = quantity;
        this.category = category;
    }
    
    
}
