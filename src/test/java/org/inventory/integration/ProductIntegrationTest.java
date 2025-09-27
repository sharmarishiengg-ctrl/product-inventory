package org.inventory.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class ProductIntegrationTest {
    
    private static WireMockServer wireMockServer;
    
    @BeforeAll
    public static void setupWireMock() {
        wireMockServer = new WireMockServer(9999);
        wireMockServer.start();

        wireMockServer.stubFor(get(urlPathEqualTo("/api/price-validation/validate"))
            .withQueryParam("sku", equalTo("FAIL001"))
            .willReturn(aResponse()
                .withStatus(500)
                .withBody("Service temporarily unavailable")));

        wireMockServer.stubFor(get(urlPathEqualTo("/api/price-validation/validate"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                    {
                        "isValid": true,
                        "suggestedPrice": 99.99,
                        "reason": "Price is within acceptable range"
                    }
                    """)));
    }

    
    @Test
    public void testCreateProductWithPriceValidation() {
        String productJson = """
            {
                "name": "Integration Test Product",
                "description": "Test with external service",
                "sku": "INT001",
                "price": 99.99,
                "quantity": 5,
                "category": "Electronics"
            }
            """;
        
        given()
            .contentType(ContentType.JSON)
            .body(productJson)
            .when().post("/api/products")
            .then()
            .statusCode(201)
            .body("priceValidated", equalTo(true));
    }
    
    @Test
    public void testCreateProductWithServiceFailure() {
        String productJson = """
            {
                "name": "Fallback Test Product",
                "description": "Test service failure",
                "sku": "FAIL001",
                "price": 199.99,
                "quantity": 3,
                "category": "Electronics"
            }
            """;
        
        given()
            .contentType(ContentType.JSON)
            .body(productJson)
            .when().post("/api/products")
            .then()
            .statusCode(201)
            .body("priceValidated", equalTo(true));
    }
}