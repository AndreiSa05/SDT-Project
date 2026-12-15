package com.sdt.parking.integration.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Configuration
class HttpClientConfiguration {
    @Bean
    RestClient paymentRestClient(@Value("${payment.service.url}") String baseUrl) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
}

@Component
public class PaymentClient {
    private final RestClient client;

    public PaymentClient(RestClient paymentRestClient) {
        this.client = paymentRestClient;
    }

    public PaymentResponse pay(Long sessionId, BigDecimal amount) {
        return client.post()
                .uri("/api/payments")
                .body(new PaymentRequest(sessionId, amount))
                .retrieve()
                .body(PaymentResponse.class);
    }

    public record PaymentRequest(Long sessionId, BigDecimal amount) {
    }

    public record PaymentResponse(
            Long id,
            Long sessionId,
            BigDecimal amount,
            String status,
            String transactionId) {
    }
}
