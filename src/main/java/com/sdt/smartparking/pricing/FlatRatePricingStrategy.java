package com.sdt.smartparking.pricing;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FlatRatePricingStrategy implements PricingStrategy {
    private final BigDecimal flatRate;
    public FlatRatePricingStrategy(BigDecimal flatRate){this.flatRate=flatRate;}
    public BigDecimal getFlatRate(){return flatRate;}
    public BigDecimal calculateCost(LocalDateTime entry, LocalDateTime exit){return flatRate;}
}
