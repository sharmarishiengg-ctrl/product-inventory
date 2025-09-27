package org.inventory.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

import java.math.BigDecimal;
import java.util.Optional;

import org.inventory.dto.PriceValidationResponse;
import org.inventory.dto.ProductRequest;
import org.inventory.dto.ProductResponse;
import org.inventory.entity.Product;
import org.inventory.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;

@QuarkusTest
class ProductServiceTest {
    
    @Inject
    ProductService productService;
    
    @InjectMock
    ProductRepository productRepository;
    
    @InjectMock
    PriceValidationService priceValidationService;
    
    @Test
    void testGetProductById() {
        Product mockProduct = new Product(
                "Test", 
                "Description", 
                "SKU001", 
                new BigDecimal("99.99"), 
                10, 
                "Electronics"
        );
        mockProduct.id = 1L;
        
        Mockito.when(productRepository.findByIdAsync(1L))
               .thenReturn(Uni.createFrom().item(Optional.of(mockProduct)));
        
        ProductResponse result = productService.getProductById(1L).await().indefinitely();
        
        assertEquals("Test", result.name);
        assertEquals("SKU001", result.sku);
    }
    
    @Test
    void testCreateProduct() {
        ProductRequest request = new ProductRequest(
                "New Product", 
                "Description", 
                "NEW001", 
                new BigDecimal("199.99"), 
                5, 
                "Electronics"
        );
        
        Product mockProduct = new Product(
                request.name, 
                request.description, 
                request.sku,
                request.price, 
                request.quantity, 
                request.category
        );
        mockProduct.id = 1L;
        
        Mockito.when(priceValidationService.validatePrice(
                anyString(),
                Mockito.any(BigDecimal.class),
                anyString()))
               .thenReturn(Uni.createFrom().item(
                   new PriceValidationResponse(true, request.price, "Valid")
               ));
        
        Mockito.when(productRepository.saveAsync(any(Product.class)))
               .thenReturn(Uni.createFrom().item(mockProduct));
        
        ProductResponse result = productService.createProduct(request).await().indefinitely();
        
        assertEquals("New Product", result.name);
        assertTrue(result.priceValidated);
    }
}
