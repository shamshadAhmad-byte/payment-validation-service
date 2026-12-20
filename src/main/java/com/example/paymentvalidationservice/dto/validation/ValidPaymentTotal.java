package com.example.paymentvalidationservice.dto.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = PaymentTotalValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPaymentTotal {

	String message() default "sum of quantity * unitAmount must equal totalAmount and fit the supported amount range";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
