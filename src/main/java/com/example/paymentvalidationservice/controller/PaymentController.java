package com.example.paymentvalidationservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.paymentvalidationservice.dto.PaymentRequest;
import com.example.paymentvalidationservice.service.interfaces.Payment;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1/payments")
public class PaymentController {

	private final Payment payment;

	public PaymentController(Payment payment) {
		this.payment = payment;
	}

	@PostMapping
	public ResponseEntity<String> createPayment(@Valid @RequestBody PaymentRequest paymentRequest) {
		return payment.createPayment(paymentRequest);
	}

	@GetMapping
	public String getPaymentStatus() {
		return "Payment service is running";
	}
}
