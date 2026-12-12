package com.sdt.payment;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentRepository payments;

    public PaymentController(PaymentRepository payments) {
        this.payments = payments;
    }

    @PostMapping
    public Payment pay(@RequestBody CreatePaymentRequest request) {
        if (request.sessionId() == null || request.amount() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "sessionId and amount are required");
        }
        if (request.amount().signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "amount must not be negative");
        }

        Optional<Payment> existingPayment = payments.findFirstBySessionId(request.sessionId());
        return existingPayment.orElseGet(() -> payments.save(
                new Payment(request.sessionId(), request.amount())));
    }

    @GetMapping("/{id}")
    public Payment find(@PathVariable Long id) {
        return payments.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"));
    }

    @GetMapping("/by-session/{sessionId}")
    public Payment findBySession(@PathVariable Long sessionId) {
        return payments.findFirstBySessionId(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"));
    }

    public record CreatePaymentRequest(Long sessionId, BigDecimal amount) {
    }
}
