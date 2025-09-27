package org.inventory.client;

import java.math.BigDecimal;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.inventory.dto.PriceValidationResponse;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@RegisterRestClient(configKey = "price-validation-api")
@jakarta.enterprise.context.ApplicationScoped
@Path("/api/price-validation")
public interface PriceValidationClient {
    
    @GET
    @Path("/validate")
    @Produces(MediaType.APPLICATION_JSON)
    Uni<PriceValidationResponse> validatePrice(
        @QueryParam("category") String category,
        @QueryParam("price") BigDecimal price,
        @QueryParam("sku") String sku
    );
}