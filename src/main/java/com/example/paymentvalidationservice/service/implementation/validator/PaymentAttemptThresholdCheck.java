package com.example.paymentvalidationservice.service.implementation.validator;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.example.paymentvalidationservice.constant.ErrorCodeEnum;
import com.example.paymentvalidationservice.dto.PaymentRequest;
import com.example.paymentvalidationservice.exception.ValidationException;
import com.example.paymentvalidationservice.repository.MerchantPaymentRequestRepository;
import com.example.paymentvalidationservice.service.interfaces.BusinessValidator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j 
@RequiredArgsConstructor
public class PaymentAttemptThresholdCheck implements BusinessValidator {

    private static final int MAX_PAYMENT_ATTEMPTS = 5;
    private static final int ATTEMPT_WINDOW_MINUTES = 2;

    private final MerchantPaymentRequestRepository merchantPaymentRequestRepository;

    @Override
    public void validate(PaymentRequest paymentRequest) {
        log.info(">> PaymentAttemptThresholdCheck: Validating payment request");

        if (paymentRequest == null || paymentRequest.getUser() == null
                || paymentRequest.getUser().getEndUserId() == null
                || paymentRequest.getUser().getEndUserId().isBlank()) {
            ErrorCodeEnum error = ErrorCodeEnum.INVALID_ARGUMENT;
            throw new ValidationException(error.getErrorCode(), error.getErrorMessage(), 400);
        }

        String endUserId = paymentRequest.getUser().getEndUserId();
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(ATTEMPT_WINDOW_MINUTES);
        long paymentAttempts = merchantPaymentRequestRepository
                .countByEndUserIdAndCreatedAtAfter(endUserId, windowStart);

        if (paymentAttempts > MAX_PAYMENT_ATTEMPTS) {
            log.info("Payment attempt threshold reached");
            ErrorCodeEnum error = ErrorCodeEnum.PAYMENT_ATTEMPT_THRESHOLD_EXCEEDED;
            throw new ValidationException(error.getErrorCode(), error.getErrorMessage(), 429);
        }
    }

}