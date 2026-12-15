package com.sdt.payment.dto;

import java.math.BigDecimal;

public record CreatePaymentRequest(Long sessionId, BigDecimal amount) {
}
