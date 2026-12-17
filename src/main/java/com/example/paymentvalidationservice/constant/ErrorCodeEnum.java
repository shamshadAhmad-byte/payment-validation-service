package com.example.paymentvalidationservice.constant;

import lombok.Getter;

@Getter 
public enum ErrorCodeEnum {

    INTERNAL_SERVER_ERROR("1000", "An unexpected error occurred"),
    INVALID_REQUEST("1002", "Payment request must not be null"),
    APPLICATION_CONTEXT_NOT_INITIALIZED("1003", "Application context is not initialized"),
    INVALID_JSON_FORMAT("1004", "Invalid JSON format"),
    HMAC_GENERATION_FAILED("1005", "Unable to generate HMAC-SHA256 signature"),
    INVALID_ARGUMENT("1006", "Invalid argument"), 
    VALIDATOR_NOT_FOUND("1007", "Validator not found"),
    DUPLICATE_TRANSACTION("1008", "A payment with this merchant transaction reference already exists"),
    PAYMENT_ATTEMPT_THRESHOLD_EXCEEDED("1009", "Payment attempt threshold exceeded"),
    STRIP_PROVIDER_CLIENT_ERROR("1010", "Payment provider rejected the request"),
    STRIP_PROVIDER_SERVER_ERROR("1011", "Payment provider encountered an error");


    private final String errorCode;
    private final String errorMessage;

    ErrorCodeEnum(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
}
