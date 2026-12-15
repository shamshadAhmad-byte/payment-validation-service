package com.example.paymentvalidationservice.service.implementation;

import java.util.List;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import com.example.paymentvalidationservice.constant.ErrorCodeEnum;
import com.example.paymentvalidationservice.constant.ValidatorRulEnum;
import com.example.paymentvalidationservice.dto.PaymentRequest;
import com.example.paymentvalidationservice.exception.ValidationException;
import com.example.paymentvalidationservice.repository.ValidationRuleRepository;
import com.example.paymentvalidationservice.service.client.StripServiceCalled;
import com.example.paymentvalidationservice.service.helper.PrepareHttpRequest;
import com.example.paymentvalidationservice.service.interfaces.Payment;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService implements Payment, ApplicationContextAware {

    private ApplicationContext applicationContext;
    private final ValidationRuleRepository validationRuleRepository;
    private final PrepareHttpRequest prepareHttpRequest;
    private final StripServiceCalled stripServiceCalled;
    private List<String> validatorNames;

    @PostConstruct
    public void init() {
        log.info("PaymentService initialized ====================================>");
        validatorNames = validationRuleRepository.findAllActiveRules();
        log.info("Active validator names: {}", validatorNames);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public String createPayment(PaymentRequest paymentRequest) {
        log.info("Processing payment");
        if (paymentRequest == null) {
            ErrorCodeEnum error = ErrorCodeEnum.INVALID_REQUEST;
            throw new ValidationException(error.getErrorCode(), error.getErrorMessage(), 400);
        }
        log.info("Payment ID: {}", paymentRequest);
        if (applicationContext == null) {
            ErrorCodeEnum error = ErrorCodeEnum.APPLICATION_CONTEXT_NOT_INITIALIZED;
            throw new ValidationException(error.getErrorCode(), error.getErrorMessage(), 500);
        }
        log.info("Active validator names: {}", validatorNames);
        validatorNames.stream()
                .map(validatorName -> ValidatorRulEnum.findByValidatorName(validatorName.trim())
                        .orElseThrow(() -> {
                            log.error("Validator not found: {}", validatorName);
                            ErrorCodeEnum error = ErrorCodeEnum.VALIDATOR_NOT_FOUND;
                            return new ValidationException(error.getErrorCode(), error.getErrorMessage(), 400);
                        }))
                .forEach(validatorRule ->
                        applicationContext.getBean(validatorRule.getValidatorClass()).validate(paymentRequest));
                        
        log.info("Payment validation completed successfully");
        return "Payment validation completed successfully";
        // return stripServiceCalled.makeRequest(prepareHttpRequest.prepareRequest(paymentRequest)).getBody();
    }
}
