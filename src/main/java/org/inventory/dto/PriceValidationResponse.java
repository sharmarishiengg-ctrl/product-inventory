package org.inventory.dto;
import java.math.BigDecimal;

public class PriceValidationResponse {
    public Boolean isValid;
    public BigDecimal suggestedPrice;
    public String reason;
    
    public PriceValidationResponse() {}
    
    public PriceValidationResponse(Boolean isValid, BigDecimal suggestedPrice, String reason) {
        this.isValid = isValid;
        this.suggestedPrice = suggestedPrice;
        this.reason = reason;
    }
}