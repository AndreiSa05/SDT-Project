package com.sdt.smartparking.domain;

import java.math.BigDecimal;

public record Payment(BigDecimal amount, PaymentStatus status, String transactionId) { }
