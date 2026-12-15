package com.sdt.parking.dto;

import java.math.BigDecimal;
import java.util.List;

public record CreateLocationRequest(
        String name,
        String address,
        List<String> spaceNumbers,
        String pricingType,
        BigDecimal price) {
}
