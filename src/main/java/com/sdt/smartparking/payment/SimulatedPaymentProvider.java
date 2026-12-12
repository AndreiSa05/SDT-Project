package com.sdt.smartparking.payment;

public class SimulatedPaymentProvider {
	public ProviderResponse makeTransaction(double value, String referenceCode) {
		return new ProviderResponse("provider-" + referenceCode, value > 0);
	}

	public record ProviderResponse(String transactionId, boolean successful) {
	}
}
