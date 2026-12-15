package com.sdt.payment.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sessionId;
    private BigDecimal amount;
    private String status;
    private String transactionId;
    private Instant createdAt = Instant.now();

    protected Payment() {
    }

    public Payment(Long sessionId, BigDecimal amount) {
        this.sessionId = sessionId;
        this.amount = amount;
        this.status = amount.signum() >= 0 ? "PAID" : "FAILED";
        this.transactionId = "sim-txn-" + sessionId + "-" + System.nanoTime();
    }

    public Long getId() {
        return id;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

