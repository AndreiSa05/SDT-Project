package com.sdt.smartparking.pricing;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface PricingStrategy { BigDecimal calculateCost(LocalDateTime entry, LocalDateTime exit); }
