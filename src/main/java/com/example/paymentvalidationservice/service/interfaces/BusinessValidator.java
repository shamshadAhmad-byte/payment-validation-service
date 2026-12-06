package com.example.paymentvalidationservice.service.interfaces;

import com.example.paymentvalidationservice.dto.PaymentRequest;

public interface BusinessValidator {
    void validate(PaymentRequest paymentRequest);
}
