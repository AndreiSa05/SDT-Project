package com.sdt.payment.service;

import com.sdt.payment.domain.Payment;
import com.sdt.payment.dto.CreatePaymentRequest;
import com.sdt.payment.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentService {
    private final PaymentRepository payments;

    public PaymentService(PaymentRepository payments) {
        this.payments = payments;
    }

    public Payment process(CreatePaymentRequest request) {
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

        return payments.findFirstBySessionId(request.sessionId())
                .orElseGet(() -> payments.save(
                        new Payment(request.sessionId(), request.amount())));
    }

    public Payment findById(Long id) {
        return payments.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"));
    }

    public Payment findBySessionId(Long sessionId) {
        return payments.findFirstBySessionId(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"));
    }
}
