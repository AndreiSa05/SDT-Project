package com.sdt.smartparking.payment;

import com.sdt.smartparking.domain.Payment;
import com.sdt.smartparking.domain.PaymentStatus;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class SimulatedPaymentProviderAdapter implements PaymentGateway {
    private final SimulatedPaymentProvider provider = new SimulatedPaymentProvider();
    public Payment pay(BigDecimal amount, String reference){
        var result=provider.makeTransaction(amount.doubleValue(), reference);
        return new Payment(amount, result.successful()?PaymentStatus.PAID:PaymentStatus.FAILED, result.transactionId());
    }
}
