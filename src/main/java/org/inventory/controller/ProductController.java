package org.inventory.controller;

import java.util.List;

import org.inventory.dto.ProductRequest;
import org.inventory.dto.ProductResponse;
import org.inventory.service.ProductService;

import io.smallrye.common.annotation.Blocking;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/products")
@Blocking
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductController {
    
    @Inject
    ProductService productService;
    
    @GET
    public Uni<List<ProductResponse>> getAllProducts() {
        return productService.getAllProducts();
    }
    
    @GET
    @Path("/{id}")
    public Uni<ProductResponse> getProductById(@PathParam("id") Long id) {
        return productService.getProductById(id);
    }
    
    @POST
    public Uni<Response> createProduct(ProductRequest request) {
        return productService.createProduct(request)
            .map(product -> Response.status(Response.Status.CREATED).entity(product).build());
    }
    
    @PUT
    @Path("/{id}")
    public Uni<ProductResponse> updateProduct(@PathParam("id") Long id, ProductRequest request) {
        return productService.updateProduct(id, request);
    }
    
    @DELETE
    @Path("/{id}")
    public Uni<Response> deleteProduct(@PathParam("id") Long id) {
        return productService.deleteProduct(id)
            .map(deleted -> Response.noContent().build());
    }
    
    @GET
    @Path("/category/{category}")
    public Uni<List<ProductResponse>> getProductsByCategory(@PathParam("category") String category) {
        return productService.getProductsByCategory(category);
    }
}