package com.sdt.payment.controller;

import com.sdt.payment.domain.Payment;
import com.sdt.payment.dto.CreatePaymentRequest;
import com.sdt.payment.service.PaymentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService payments;

    public PaymentController(PaymentService payments) {
        this.payments = payments;
    }

    @PostMapping
    public Payment pay(@RequestBody CreatePaymentRequest request) {
        return payments.process(request);
    }

    @GetMapping("/{id}")
    public Payment find(@PathVariable Long id) {
        return payments.findById(id);
    }

    @GetMapping("/by-session/{sessionId}")
    public Payment findBySession(@PathVariable Long sessionId) {
        return payments.findBySessionId(sessionId);
    }
}
