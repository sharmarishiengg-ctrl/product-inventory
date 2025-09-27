package org.inventory.repository;

import java.util.List;
import java.util.Optional;

import org.inventory.entity.Product;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProductRepository implements PanacheRepository<Product> {
    
	  public Uni<List<Product>> findAllAsync() {
	        return Uni.createFrom().item(() -> listAll());
	}
    
    public Uni<Optional<Product>> findByIdAsync(Long id) {
        return Uni.createFrom().item(findByIdOptional(id));
    }
    
    public Uni<Optional<Product>> findBySku(String sku) {
        return Uni.createFrom().item(find("sku", sku).firstResultOptional());
    }
    
    public Uni<List<Product>> findByCategory(String category) {
        return Uni.createFrom().item(() -> list("category", category));
    }
    
    public Uni<Product> saveAsync(Product product) {
        return Uni.createFrom().item(() -> {
            persist(product);
            return product;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }
    
    public Uni<Boolean> deleteByIdAsync(Long id) {
        return Uni.createFrom().item(deleteById(id));
    }
}