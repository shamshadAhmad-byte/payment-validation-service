package com.example.paymentvalidationservice.constant;

import com.example.paymentvalidationservice.service.implementation.validator.DuplicateTxnValidation;
import com.example.paymentvalidationservice.service.implementation.validator.ValidatorCheck2;
import com.example.paymentvalidationservice.service.interfaces.Validator;

import java.util.Optional;

public enum ValidatorRulEnum {

    CHECK1("DUPLICATE_TXN_RULE", DuplicateTxnValidation.class),
    CHECK2("PAYMENT_ATTEMPT_THRESHOLD_RULE", ValidatorCheck2.class);

    private final String validatorName;
    private final Class<? extends Validator> validatorClass;

    ValidatorRulEnum(String validatorName, Class<? extends Validator> validatorClass) {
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

    public Class<? extends Validator> getValidatorClass() {
        return validatorClass;
    }
}
