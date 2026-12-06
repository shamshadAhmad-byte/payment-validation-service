package com.example.paymentvalidationservice.constant;

import java.util.Optional;

import com.example.paymentvalidationservice.service.implementation.validator.DuplicateTxnValidationCheck;
import com.example.paymentvalidationservice.service.implementation.validator.PaymentAttemptThresholdCheck;
import com.example.paymentvalidationservice.service.interfaces.BusinessValidator;

public enum ValidatorRulEnum {

    CHECK1("DUPLICATE_TXN_RULE", DuplicateTxnValidationCheck.class),
    CHECK2("PAYMENT_ATTEMPT_THRESHOLD_RULE", PaymentAttemptThresholdCheck.class);

    private final String validatorName;
    private final Class<? extends BusinessValidator> validatorClass;

    ValidatorRulEnum(String validatorName, Class<? extends BusinessValidator> validatorClass) {
        this.validatorName = validatorName;
        this.validatorClass = validatorClass; 
    }

    public String getValidatorName() {
        return validatorName;
    }

    public static Optional<ValidatorRulEnum> findByValidatorName(String validatorName) {
        for (ValidatorRulEnum validatorRule : values()) {
            if (validatorRule.validatorName.equals(validatorName)) {
                return Optional.of(validatorRule);
            }
        }
        return Optional.empty();
    }

    public Class<? extends BusinessValidator> getValidatorClass() {
        return validatorClass;
    }
}
