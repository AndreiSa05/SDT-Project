package com.sdt.smartparking.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

public class HourlyPricingStrategy implements PricingStrategy {
    private final BigDecimal pricePerHour;
    public HourlyPricingStrategy(BigDecimal pricePerHour){this.pricePerHour=pricePerHour;}
    public BigDecimal getPricePerHour(){return pricePerHour;}
    public BigDecimal calculateCost(LocalDateTime entry, LocalDateTime exit){ long minutes=Math.max(1, Duration.between(entry, exit).toMinutes()); long hours=(minutes+59)/60; return pricePerHour.multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP); }
}
