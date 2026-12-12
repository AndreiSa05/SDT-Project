package com.sdt.smartparking.service;

import com.sdt.smartparking.builder.ParkingLocationBuilder;
import com.sdt.smartparking.domain.*;
import com.sdt.smartparking.events.*;
import com.sdt.smartparking.payment.SimulatedPaymentProviderAdapter;
import com.sdt.smartparking.pricing.HourlyPricingStrategy;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ParkingPatternsTest {
	@Test
	void builderCreatesConfiguredLocation() {
		var location = new ParkingLocationBuilder().withName("Central").withAddress("Main Street")
				.addSpace(new ParkingSpace(1L, "A1")).withPricingStrategy(new HourlyPricingStrategy(BigDecimal.TEN))
				.build();
		assertEquals("Central", location.getName());
		assertEquals(1, location.getSpaces().size());
	}

	@Test
	void strategyCalculatesHourlyCost() {
		var strategy = new HourlyPricingStrategy(BigDecimal.TEN);
		var start = LocalDateTime.of(2026, 1, 1, 10, 0);
		assertEquals(new BigDecimal("20.00"), strategy.calculateCost(start, start.plusMinutes(61)));
	}

	@Test
	void adapterProcessesSimulatedPayment() {
		var payment = new SimulatedPaymentProviderAdapter().pay(new BigDecimal("12.50"), "session-1");
		assertEquals(PaymentStatus.PAID, payment.status());
	}

	@Test
	void observerReceivesEvent() {
		var observer = new UserNotificationObserver();
		var subjectWithObserver = new ParkingEventSubject(List.of(observer));
		subjectWithObserver.publish(new ParkingEvent("TEST", 1L, LocalDateTime.now()));
		assertEquals(1, observer.getMessages().size());
	}
}
