package org.inventory.service;

import java.util.List;
import java.util.stream.Collectors;

import org.inventory.dto.ProductRequest;
import org.inventory.dto.ProductResponse;
import org.inventory.entity.Product;
import org.inventory.exception.ProductNotFoundException;
import org.inventory.repository.ProductRepository;
import org.inventory.dto.PriceValidationResponse;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ProductService {
    
    @Inject
    ProductRepository productRepository;
    
    @Inject
    PriceValidationService priceValidationService;
    
    public Uni<List<ProductResponse>> getAllProducts() {
        return productRepository.findAllAsync()
            .map(products -> products.stream()
                .map(ProductResponse::from)
                .collect(Collectors.toList()));
    }
    
    public Uni<ProductResponse> getProductById(Long id) {
        return productRepository.findByIdAsync(id)
            .map(optProduct -> optProduct
                .map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id)));
    }
    
    @Transactional
    public Uni<ProductResponse> createProduct(ProductRequest request) {
        return priceValidationService.validatePrice(request.category, request.price, request.sku)
            .flatMap(validation -> {
                Product product = new Product(
                    request.name, request.description, request.sku,
                    request.price, request.quantity, request.category
                );
                
                return productRepository.saveAsync(product)
                    .map(savedProduct -> ProductResponse.from(savedProduct, validation.isValid));
            });
    }
    
    @Transactional
    public Uni<ProductResponse> updateProduct(Long id, ProductRequest request) {
        return productRepository.findByIdAsync(id)
            .flatMap(optProduct -> {
                if (optProduct.isEmpty()) {
                    throw new ProductNotFoundException("Product not found with id: " + id);
                }
                
                Product product = optProduct.get();
                return priceValidationService.validatePrice(request.category, request.price, request.sku)
                    .flatMap(validation -> {
                        product.name = request.name;
                        product.description = request.description;
                        product.sku = request.sku;
                        product.price = request.price;
                        product.quantity = request.quantity;
                        product.category = request.category;
                        
                        return productRepository.saveAsync(product)
                            .map(updatedProduct -> ProductResponse.from(updatedProduct, validation.isValid));
                    });
            });
    }
    
    @Transactional
    public Uni<Boolean> deleteProduct(Long id) {
        return productRepository.deleteByIdAsync(id)
            .map(deleted -> {
                if (!deleted) {
                    throw new ProductNotFoundException("Product not found with id: " + id);
                }
                return true;
            });
    }
    
    public Uni<List<ProductResponse>> getProductsByCategory(String category) {
        return productRepository.findByCategory(category)
            .map(products -> products.stream()
                .map(ProductResponse::from)
                .collect(Collectors.toList()));
    }
}