package com.example.paymentvalidationservice.dto.validation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.example.paymentvalidationservice.dto.PaymentRequest;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class PaymentTotalValidatorTest {

	private static ValidatorFactory validatorFactory;
	private static Validator validator;

	@BeforeAll
	static void setUpValidator() {
		validatorFactory = Validation.buildDefaultValidatorFactory();
		validator = validatorFactory.getValidator();
	}

	@AfterAll
	static void closeValidatorFactory() {
		validatorFactory.close();
	}

	@Test
	void acceptsTotalMatchingLineItemAmounts() {
		PaymentRequest.Payment payment = payment(1100, item(2, 500), item(1, 100));

		assertFalse(hasTotalViolation(payment));
	}

	@Test
	void rejectsTotalThatDoesNotMatchLineItemAmounts() {
		PaymentRequest.Payment payment = payment(1000, item(2, 500), item(1, 100));

		assertTrue(hasTotalViolation(payment));
	}

	@Test
	void rejectsLineItemSumThatOverflowsLong() {
		int maxAmount = Integer.MAX_VALUE;
		PaymentRequest.Payment payment = payment(
				1,
				item(maxAmount, maxAmount),
				item(maxAmount, maxAmount),
				item(maxAmount, maxAmount));

		assertTrue(hasTotalViolation(payment));
	}

	private static PaymentRequest.Payment payment(
			int totalAmount,
			PaymentRequest.LineItem... lineItems) {
		PaymentRequest.Payment payment = new PaymentRequest.Payment();
		payment.setTotalAmount(totalAmount);
		payment.setLineItems(List.of(lineItems));
		return payment;
	}

	private static PaymentRequest.LineItem item(int quantity, int unitAmount) {
		PaymentRequest.LineItem item = new PaymentRequest.LineItem();
		item.setQuantity(quantity);
		item.setUnitAmount(unitAmount);
		return item;
	}

	private static boolean hasTotalViolation(PaymentRequest.Payment payment) {
		Set<ConstraintViolation<PaymentRequest.Payment>> violations = validator.validate(payment);
		return violations.stream().anyMatch(violation ->
				violation.getConstraintDescriptor().getAnnotation().annotationType()
						.equals(ValidPaymentTotal.class));
	}
}
