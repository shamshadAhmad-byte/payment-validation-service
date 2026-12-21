package com.example.paymentvalidationservice.dto.validation;

import com.example.paymentvalidationservice.dto.PaymentRequest;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PaymentTotalValidator
		implements ConstraintValidator<ValidPaymentTotal, PaymentRequest.Payment> {

	@Override
	public boolean isValid(PaymentRequest.Payment payment, ConstraintValidatorContext context) {
		if (payment == null
				|| payment.getTotalAmount() == null
				|| payment.getTotalAmount() <= 0
				|| payment.getLineItems() == null
				|| payment.getLineItems().isEmpty()) {
			return true;
		}

		long sum = 0;
		try {
			for (PaymentRequest.LineItem item : payment.getLineItems()) {
				if (item == null
						|| item.getQuantity() == null
						|| item.getUnitAmount() == null
						|| item.getQuantity() <= 0
						|| item.getUnitAmount() < 0) {
					return true;
				}

				long lineTotal = Math.multiplyExact(
						item.getQuantity().longValue(),
						item.getUnitAmount().longValue());
				sum = Math.addExact(sum, lineTotal);
			}
		} catch (ArithmeticException exception) {
			return false;
		}

		return sum == payment.getTotalAmount().longValue();
	}
}
