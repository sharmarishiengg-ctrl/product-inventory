package org.inventory.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import io.restassured.http.ContentType;
import org.inventory.client.PriceValidationClient;
import org.inventory.dto.PriceValidationResponse;
import io.smallrye.mutiny.Uni;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@QuarkusTest
public class ProductControllerTest {

    @InjectMock
    PriceValidationClient priceValidationClient;

    @BeforeEach
    void setupMock() {
        when(priceValidationClient.validatePrice(anyString(), any(BigDecimal.class), anyString()))
            .thenReturn(Uni.createFrom().item(
                new PriceValidationResponse(true, BigDecimal.valueOf(100000.00), "Mocked OK")
            ));
    }

    @Test
    public void testGetAllProducts() {
        given()
            .when().get("/api/products")
            .then()
            .statusCode(200)
            .body("size()", greaterThan(0));
    }

    @Test
    public void testGetProductById() {
        given()
            .when().get("/api/products/1")
            .then()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("name", notNullValue());
    }

    @Test
    public void testCreateProduct() {
        String productJson = """
            {
                "name": "Test Product",
                "description": "Test Description",
                "sku": "TEST001",
                "price": 99.99,
                "quantity": 10,
                "category": "Test"
            }
            """;

        given()
            .contentType(ContentType.JSON)
            .body(productJson)
            .when().post("/api/products")
            .then()
            .statusCode(201)
            .body("name", equalTo("Test Product"))
            .body("sku", equalTo("TEST001"));
    }

    @Test
    public void testUpdateProduct() {
        String updatedProductJson = """
            {
                "name": "Updated Product",
                "description": "Updated Description",
                "sku": "UPD001",
                "price": 149.99,
                "quantity": 15,
                "category": "Updated"
            }
            """;

        given()
            .contentType(ContentType.JSON)
            .body(updatedProductJson)
            .when().put("/api/products/1")
            .then()
            .statusCode(200)
            .body("name", equalTo("Updated Product"));
    }

    @Test
    public void testDeleteProduct() {
        given()
            .when().delete("/api/products/2")
            .then()
            .statusCode(204);
    }

    @Test
    public void testGetProductNotFound() {
        given()
            .when().get("/api/products/999")
            .then()
            .statusCode(404);
    }
}
