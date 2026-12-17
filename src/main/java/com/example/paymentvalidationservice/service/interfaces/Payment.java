package com.example.paymentvalidationservice.service.interfaces;

import org.springframework.http.ResponseEntity;

import com.example.paymentvalidationservice.dto.PaymentRequest;

public interface Payment {

	ResponseEntity<String> createPayment(PaymentRequest paymentRequest);

}
