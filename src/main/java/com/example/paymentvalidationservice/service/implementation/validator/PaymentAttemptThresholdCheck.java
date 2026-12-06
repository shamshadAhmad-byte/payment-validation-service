package com.example.paymentvalidationservice.service.implementation.validator;

import org.springframework.stereotype.Service;

import com.example.paymentvalidationservice.dto.PaymentRequest;
import com.example.paymentvalidationservice.service.interfaces.BusinessValidator;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j 
public class PaymentAttemptThresholdCheck implements BusinessValidator {


    @Override
    public void validate(PaymentRequest paymentRequest) {
        // Implement your validation logic here
        log.info(">> ValidateCheck2: Validating payment request");

        // Add more validation checks as needed
    }

}