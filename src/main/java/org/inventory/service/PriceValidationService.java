package org.inventory.service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.inventory.client.PriceValidationClient;
import org.inventory.dto.PriceValidationResponse;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class PriceValidationService {
    
    @Inject
    @RestClient
    PriceValidationClient priceValidationClient;
    
    @Timeout(value = 5, unit = ChronoUnit.SECONDS)
    @CircuitBreaker(requestVolumeThreshold = 10, failureRatio = 0.5, delay = 10000)
    public Uni<PriceValidationResponse> validatePrice(String category, BigDecimal price, String sku) {
        return priceValidationClient.validatePrice(category, price, sku)
            .onFailure()
            .recoverWithItem(throwable -> new PriceValidationResponse(
                true, price, "Validation service unavailable - using default validation"
            ));
    }



}