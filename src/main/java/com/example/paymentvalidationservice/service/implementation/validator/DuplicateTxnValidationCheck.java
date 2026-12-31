package com.example.paymentvalidationservice.service.implementation.validator;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.example.paymentvalidationservice.constant.ErrorCodeEnum;
import com.example.paymentvalidationservice.dto.PaymentRequest;
import com.example.paymentvalidationservice.entity.MerchantPaymentRequestEntity;
import com.example.paymentvalidationservice.exception.ValidationException;
import com.example.paymentvalidationservice.repository.MerchantPaymentRequestRepository;
import com.example.paymentvalidationservice.service.interfaces.BusinessValidator;
import com.example.paymentvalidationservice.utils.JsonUtil;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DuplicateTxnValidationCheck implements BusinessValidator {

    private final MerchantPaymentRequestRepository merchantPaymentRequestRepository;

    public DuplicateTxnValidationCheck(MerchantPaymentRequestRepository merchantPaymentRequestRepository) {
        this.merchantPaymentRequestRepository = merchantPaymentRequestRepository;
    }

    @Override
    public void validate(PaymentRequest paymentRequest) {
        log.info(">> ValidateCheck: Validating payment request for Duplicate transaction check");

        try {
            MerchantPaymentRequestEntity merchantPaymentRequestEntity = new MerchantPaymentRequestEntity();
            merchantPaymentRequestEntity.setEndUserId(paymentRequest.getUser().getEndUserId());
            merchantPaymentRequestEntity.setMerchantTxnReference(paymentRequest.getPayment().getMerchantTxnRef());
            merchantPaymentRequestEntity.setTransactionRequest(JsonUtil.compactJson(paymentRequest));
            merchantPaymentRequestRepository.save(merchantPaymentRequestEntity);
        } catch (DataIntegrityViolationException exception) {
            log.error("Failed to save merchant payment request", exception);
            ErrorCodeEnum error = ErrorCodeEnum.DUPLICATE_TRANSACTION;
            throw new ValidationException(error.getErrorCode(), error.getErrorMessage(), 409);
        }
    }

}

