package com.sdt.payment.service;

import com.sdt.payment.domain.Payment;
import com.sdt.payment.dto.CreatePaymentRequest;
import com.sdt.payment.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {
    @Mock
    private PaymentRepository payments;

    @InjectMocks
    private PaymentService service;

    @Test
    void createsPaymentWhenSessionHasNoExistingPayment() {
        Payment payment = new Payment(42L, new BigDecimal("12.50"));
        when(payments.findFirstBySessionId(42L)).thenReturn(Optional.empty());
        when(payments.save(any(Payment.class))).thenReturn(payment);

        Payment result = service.process(
                new CreatePaymentRequest(42L, new BigDecimal("12.50")));

        assertSame(payment, result);
        verify(payments).save(any(Payment.class));
    }

    @Test
    void reusesExistingPaymentForTheSameSession() {
        Payment existingPayment = new Payment(42L, new BigDecimal("12.50"));
        when(payments.findFirstBySessionId(42L)).thenReturn(Optional.of(existingPayment));

        Payment result = service.process(
                new CreatePaymentRequest(42L, new BigDecimal("20.00")));

        assertSame(existingPayment, result);
        verify(payments, never()).save(any(Payment.class));
    }

    @Test
    void rejectsNegativePaymentAmount() {
        assertThrows(
                ResponseStatusException.class,
                () -> service.process(new CreatePaymentRequest(
                        42L,
                        new BigDecimal("-1.00"))));
        verify(payments, never()).save(any(Payment.class));
    }
}
