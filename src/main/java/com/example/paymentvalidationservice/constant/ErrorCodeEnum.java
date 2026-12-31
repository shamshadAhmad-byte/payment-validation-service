package com.example.paymentvalidationservice.constant;

import lombok.Getter;

@Getter 
public enum ErrorCodeEnum {

    INTERNAL_SERVER_ERROR("10000", "An unexpected error occurred"),
    INVALID_REQUEST("10002", "Payment request must not be null"),
    APPLICATION_CONTEXT_NOT_INITIALIZED("10003", "Application context is not initialized"),
    INVALID_JSON_FORMAT("10004", "Invalid JSON format"),
    HMAC_GENERATION_FAILED("10005", "Unable to generate HMAC-SHA256 signature"),
    INVALID_ARGUMENT("10006", "Invalid argument"), 
    VALIDATOR_NOT_FOUND("10007", "Validator not found"),
    DUPLICATE_TRANSACTION("10008", "A payment with this merchant transaction reference already exists"),
    PAYMENT_ATTEMPT_THRESHOLD_EXCEEDED("10009", "Payment attempt threshold exceeded"),
    STRIP_PROVIDER_CLIENT_ERROR("10010", "Payment provider rejected the request"),
    STRIP_PROVIDER_SERVER_ERROR("10011", "Payment provider encountered an error"),
    MISSING_PAYMENT_SIGNATURE("10012", "Payment signature header is required"),
    INVALID_PAYMENT_SIGNATURE("10013", "The provided payment signature is invalid"),
    HMAC_VALIDATION_FAILED("10014", "Unable to validate the payment signature");

    public static final String PAYMENT_SIGNATURE_HEADER = "X-Payment-Signature";
    public static final String HMAC_SECRET = "your_secret_key";
    public static final String VERIFIED_AUTHENTICATION = "verified";
    public static final String UNVERIFIED_AUTHENTICATION = "unverified";
    public static final String APPLICATION_JSON = "application/json";


    private final String errorCode;
    private final String errorMessage;

    ErrorCodeEnum(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
}
