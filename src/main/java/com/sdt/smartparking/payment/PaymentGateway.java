package com.sdt.smartparking.payment;

import com.sdt.smartparking.domain.Payment;
import java.math.BigDecimal;

public interface PaymentGateway { Payment pay(BigDecimal amount, String reference); }
